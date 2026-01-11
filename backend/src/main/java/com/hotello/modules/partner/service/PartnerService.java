package com.hotello.modules.partner.service;

import com.hotello.modules.partner.dto.request.PartnerCreateRequest;
import com.hotello.modules.partner.dto.response.PartnerResponse;
import com.hotello.modules.partner.model.Partner;
import com.hotello.modules.partner.repository.PartnerRepository;
import com.hotello.modules.goong.dto.PlaceDetail;
import com.hotello.modules.goong.service.GoongService;
import com.hotello.common.exception.ResourceNotFoundException;
import com.hotello.common.exception.DuplicateResourceException;

import org.springframework.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import com.hotello.modules.partner.repository.PartnerImageRepository;
import com.hotello.modules.partner.repository.ReviewRepository;

/**
 * Service for managing hotel partners
 * Address information is stored directly in Partner entity using Goong.io API
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PartnerService {

    private final PartnerRepository partnerRepository;
    private final PartnerImageRepository partnerImageRepository;
    private final ReviewRepository reviewRepository;
    private final GoongService goongService;
    private final com.hotello.modules.hotel.service.RoomAvailabilityService roomAvailabilityService;

    @Transactional(readOnly = true)
    public List<PartnerResponse> getAllPartners(String status) {
        log.info("Fetching partners with status: {}", status);
        List<Partner> partners;

        if (StringUtils.hasText(status)) {
            partners = partnerRepository.findAllByStatus(status);
        } else {
            partners = partnerRepository.findAll();
        }

        return partners.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PartnerResponse createPartner(PartnerCreateRequest request) {
        log.info("Creating partner with name: {}", request.getPartnerName());

        // Business Logic 1: Check if contact email already exists
        if (partnerRepository.existsByContactEmail(request.getContactEmail())) {
            throw new DuplicateResourceException("Partner", "contact email", request.getContactEmail());
        }

        // Business Logic 2: Check if contact phone already exists
        if (partnerRepository.existsByContactPhone(request.getContactPhone())) {
            throw new DuplicateResourceException("Partner", "contact phone", request.getContactPhone());
        }

        // Create Partner entity
        Partner partner = new Partner();
        partner.setPartnerName(request.getPartnerName());
        partner.setDescription(request.getDescription());
        partner.setContactEmail(request.getContactEmail());
        partner.setContactPhone(request.getContactPhone());
        partner.setStatus("PENDING");
        partner.setCreatedAt(LocalDate.now());

        // Set address fields
        // If placeId is provided, fetch details from Goong API
        if (StringUtils.hasText(request.getPlaceId())) {
            try {
                PlaceDetail detail = goongService.getPlaceDetail(request.getPlaceId());
                if (detail != null) {
                    partner.setPlaceId(request.getPlaceId());
                    partner.setFullAddress(detail.getFormattedAddress());
                    partner.setLatitude(detail.getLatitude());
                    partner.setLongitude(detail.getLongitude());
                    partner.setProvince(detail.getProvince());
                    partner.setDistrict(detail.getDistrict());
                    partner.setWard(detail.getCommune());
                }
            } catch (Exception e) {
                log.warn("Failed to fetch place details from Goong API: {}", e.getMessage());
                // Fallback to provided fields
                setAddressFromRequest(partner, request);
            }
        } else {
            // Use provided address fields directly
            setAddressFromRequest(partner, request);
        }

        Partner savedPartner = partnerRepository.save(partner);
        log.info("Partner created successfully with ID: {}", savedPartner.getId());

        return mapToResponse(savedPartner);
    }

    @Transactional(readOnly = true)
    public PartnerResponse getPartnerById(Integer id) {
        log.info("Fetching partner with ID: {}", id);
        Partner partner = partnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partner", "ID", id));
        return mapToResponse(partner);
    }

    @Transactional
    public PartnerResponse updatePartner(Integer id, PartnerCreateRequest request) {
        log.info("Updating partner with ID: {}", id);

        Partner partner = partnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partner", "ID", id));

        // Check for duplicate email (excluding current partner)
        if (!partner.getContactEmail().equals(request.getContactEmail()) &&
                partnerRepository.existsByContactEmail(request.getContactEmail())) {
            throw new DuplicateResourceException("Partner", "contact email", request.getContactEmail());
        }

        // Check for duplicate phone (excluding current partner)
        if (!partner.getContactPhone().equals(request.getContactPhone()) &&
                partnerRepository.existsByContactPhone(request.getContactPhone())) {
            throw new DuplicateResourceException("Partner", "contact phone", request.getContactPhone());
        }

        // Update basic fields
        partner.setPartnerName(request.getPartnerName());
        partner.setDescription(request.getDescription());
        partner.setContactEmail(request.getContactEmail());
        partner.setContactPhone(request.getContactPhone());

        // Update address fields
        if (StringUtils.hasText(request.getPlaceId())) {
            try {
                PlaceDetail detail = goongService.getPlaceDetail(request.getPlaceId());
                if (detail != null) {
                    partner.setPlaceId(request.getPlaceId());
                    partner.setFullAddress(detail.getFormattedAddress());
                    partner.setLatitude(detail.getLatitude());
                    partner.setLongitude(detail.getLongitude());
                    partner.setProvince(detail.getProvince());
                    partner.setDistrict(detail.getDistrict());
                    partner.setWard(detail.getCommune());
                }
            } catch (Exception e) {
                log.warn("Failed to fetch place details from Goong API: {}", e.getMessage());
                setAddressFromRequest(partner, request);
            }
        } else {
            setAddressFromRequest(partner, request);
        }

        Partner savedPartner = partnerRepository.save(partner);
        log.info("Partner with ID: {} updated successfully.", id);

        return mapToResponse(savedPartner);
    }

    @Transactional
    public void deletePartner(Integer id) {
        log.info("Deleting partner with ID: {}", id);

        if (!partnerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Partner", "ID", id);
        }

        partnerRepository.deleteById(id);
        log.info("Partner with ID: {} deleted successfully.", id);
    }

    /**
     * Search partners by location (simple version without pricing)
     * 
     * @param province Province name (optional)
     * @param district District name (optional)
     * @param status   Partner status (default: ACTIVE)
     * @return List of matching partners
     */
    @Transactional(readOnly = true)
    public List<PartnerResponse> searchPartners(String province, String district, String status) {
        log.info("Searching partners - province: {}, district: {}, status: {}", province, district, status);

        String searchStatus = StringUtils.hasText(status) ? status : "ACTIVE";
        List<Partner> partners;

        if (StringUtils.hasText(province) && StringUtils.hasText(district)) {
            // Search by both province and district
            partners = partnerRepository
                    .findByProvinceContainingIgnoreCaseAndDistrictContainingIgnoreCaseAndStatus(
                            province, district, searchStatus);
        } else if (StringUtils.hasText(province)) {
            // Search by province only
            partners = partnerRepository.findByProvinceContainingIgnoreCaseAndStatus(province, searchStatus);
        } else {
            // No location filter, return all by status
            partners = partnerRepository.findAllByStatus(searchStatus);
        }

        log.info("Found {} partners matching search criteria", partners.size());

        return partners.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Search partners with room pricing and availability
     * Filters partners that can accommodate guest count and sorts by price
     * 
     * @param province   Province name (optional)
     * @param district   District name (optional)
     * @param status     Partner status (default: ACTIVE)
     * @param guestCount Number of guests (default: 2)
     * @return List of partners with pricing info, sorted by total price ascending
     */
    @Transactional(readOnly = true)
    public List<PartnerResponse> searchPartnersWithPricing(String province, String district, String status,
            Integer guestCount, Integer nights) {
        log.info("Searching partners with pricing - province: {}, district: {}, status: {}, guests: {}",
                province, district, status, guestCount);

        int guests = (guestCount != null && guestCount > 0) ? guestCount : 2;
        int numNights = (nights != null && nights > 0) ? nights : 1;
        String searchStatus = StringUtils.hasText(status) ? status : "ACTIVE";
        List<Partner> partners;

        if (StringUtils.hasText(province) && StringUtils.hasText(district)) {
            partners = partnerRepository
                    .findByProvinceContainingIgnoreCaseAndDistrictContainingIgnoreCaseAndStatus(
                            province, district, searchStatus);
        } else if (StringUtils.hasText(province)) {
            partners = partnerRepository.findByProvinceContainingIgnoreCaseAndStatus(province, searchStatus);
        } else {
            partners = partnerRepository.findAllByStatus(searchStatus);
        }

        log.info("Found {} partners, filtering by room availability for {} guests", partners.size(), guests);

        // Map to response with pricing, filter out those without available rooms
        List<PartnerResponse> responses = partners.stream()
                .map(partner -> mapToResponseWithPricing(partner, guests, numNights))
                .filter(response -> response.getDiscountedPrice() != null) // Only partners with available rooms
                .collect(Collectors.toList());

        // Sort by total price ascending
        responses.sort((a, b) -> a.getTotalPriceWithTax().compareTo(b.getTotalPriceWithTax()));

        log.info("Returning {} partners with available rooms, sorted by price", responses.size());
        return responses;
    }

    /**
     * Find partners near a location
     * 
     * @param latitude  Center latitude
     * @param longitude Center longitude
     * @param radiusKm  Search radius in kilometers
     * @return List of partners within the radius
     */
    @Transactional(readOnly = true)
    public List<PartnerResponse> findPartnersNearby(Double latitude, Double longitude, Double radiusKm) {
        log.info("Finding partners near ({}, {}) within {} km", latitude, longitude, radiusKm);

        // Use Haversine formula in repository or calculate in memory
        List<Partner> allPartners = partnerRepository.findAll();

        return allPartners.stream()
                .filter(p -> p.getLatitude() != null && p.getLongitude() != null)
                .filter(p -> calculateDistance(latitude, longitude, p.getLatitude(), p.getLongitude()) <= radiusKm)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all image URLs for a partner
     * 
     * @param partnerId Partner ID
     * @return List of image URLs ordered by display order
     */
    @Transactional(readOnly = true)
    public List<String> getPartnerImageUrls(Integer partnerId) {
        log.info("Fetching images for partner ID: {}", partnerId);

        return partnerImageRepository.findByPartnerIdOrderByDisplayOrder(partnerId)
                .stream()
                .map(com.hotello.modules.partner.model.PartnerImage::getImageUrl)
                .collect(Collectors.toList());
    }

    // ==================== Private Helper Methods ====================

    private void setAddressFromRequest(Partner partner, PartnerCreateRequest request) {
        partner.setFullAddress(request.getFullAddress());
        partner.setPlaceId(request.getPlaceId());
        partner.setLatitude(request.getLatitude());
        partner.setLongitude(request.getLongitude());
        partner.setProvince(request.getProvince());
        partner.setDistrict(request.getDistrict());
        partner.setWard(request.getWard());
    }

    private PartnerResponse mapToResponse(Partner partner) {
        // Fetch primary image
        String primaryImageUrl = partnerImageRepository
                .findPrimaryImageByPartnerId(partner.getId())
                .map(partnerImage -> partnerImage.getImageUrl())
                .orElse(null);

        return PartnerResponse.builder()
                .partnerId(partner.getId())
                .partnerName(partner.getPartnerName())
                .description(partner.getDescription())
                .contactEmail(partner.getContactEmail())
                .contactPhone(partner.getContactPhone())
                .status(partner.getStatus())
                .createdAt(partner.getCreatedAt())
                .primaryImageUrl(primaryImageUrl)
                .fullAddress(partner.getFullAddress())
                .placeId(partner.getPlaceId())
                .latitude(partner.getLatitude())
                .longitude(partner.getLongitude())
                .province(partner.getProvince())
                .district(partner.getDistrict())
                .ward(partner.getWard())
                .rating(reviewRepository.getAverageRatingByPartnerId(partner.getId()))
                .reviewCount(reviewRepository.countByPartnerId(partner.getId()))
                .build();
    }

    /**
     * Map Partner to PartnerResponse with room pricing information
     * Returns null pricing fields if no suitable rooms available
     */
    private PartnerResponse mapToResponseWithPricing(Partner partner, int guestCount, int nights) {
        // Fetch primary image
        String primaryImageUrl = partnerImageRepository
                .findPrimaryImageByPartnerId(partner.getId())
                .map(partnerImage -> partnerImage.getImageUrl())
                .orElse(null);

        // Find cheapest available room type
        com.hotello.modules.hotel.model.RoomType cheapestRoom = roomAvailabilityService
                .findCheapestAvailableRoomType(partner, guestCount);

        if (cheapestRoom == null) {
            // No available rooms - return basic info without pricing
            log.debug("Partner {} has no available rooms for {} guests", partner.getId(), guestCount);
            return PartnerResponse.builder()
                    .partnerId(partner.getId())
                    .partnerName(partner.getPartnerName())
                    .description(partner.getDescription())
                    .contactEmail(partner.getContactEmail())
                    .contactPhone(partner.getContactPhone())
                    .status(partner.getStatus())
                    .createdAt(partner.getCreatedAt())
                    .primaryImageUrl(primaryImageUrl)
                    .fullAddress(partner.getFullAddress())
                    .placeId(partner.getPlaceId())
                    .latitude(partner.getLatitude())
                    .longitude(partner.getLongitude())
                    .province(partner.getProvince())
                    .district(partner.getDistrict())
                    .ward(partner.getWard())
                    .rating(reviewRepository.getAverageRatingByPartnerId(partner.getId()))
                    .reviewCount(reviewRepository.countByPartnerId(partner.getId()))
                    .build();
        }

        // Calculate pricing
        int roomsNeeded = roomAvailabilityService.calculateRoomsNeeded(cheapestRoom, guestCount);
        java.math.BigDecimal totalPrice = roomAvailabilityService.calculateTotalPriceWithTax(cheapestRoom.getPrice(),
                roomsNeeded, nights);
        long availableCount = roomAvailabilityService.getAvailableRoomCount(cheapestRoom);

        return PartnerResponse.builder()
                .partnerId(partner.getId())
                .partnerName(partner.getPartnerName())
                .description(partner.getDescription())
                .contactEmail(partner.getContactEmail())
                .contactPhone(partner.getContactPhone())
                .status(partner.getStatus())
                .createdAt(partner.getCreatedAt())
                .primaryImageUrl(primaryImageUrl)
                .fullAddress(partner.getFullAddress())
                .placeId(partner.getPlaceId())
                .latitude(partner.getLatitude())
                .longitude(partner.getLongitude())
                .province(partner.getProvince())
                .district(partner.getDistrict())
                .ward(partner.getWard())
                // Pricing fields
                .basePrice(cheapestRoom.getBasePrice())
                .discountedPrice(cheapestRoom.getPrice())
                .totalPriceWithTax(totalPrice)
                .roomsNeeded(roomsNeeded)
                .availableRooms((int) availableCount)
                .roomTypeName(cheapestRoom.getTypeName())
                .rating(reviewRepository.getAverageRatingByPartnerId(partner.getId()))
                .reviewCount(reviewRepository.countByPartnerId(partner.getId()))
                .build();
    }

    /**
     * Calculate distance between two points using Haversine formula
     * 
     * @return Distance in kilometers
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth's radius in km

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }
}
