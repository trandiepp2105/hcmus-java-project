package com.hotello.modules.hotel.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hotello.common.dto.response.PageResponse;
import com.hotello.modules.hotel.dto.request.RoomTypeRequestDTO;
import com.hotello.modules.hotel.dto.response.RoomTypeResponseDTO;
import com.hotello.modules.hotel.exception.InvalidDataException;
import com.hotello.modules.hotel.exception.ResourceNotFoundException;
import com.hotello.modules.hotel.model.RoomType;
import com.hotello.modules.hotel.repository.RoomRepository;
import com.hotello.modules.hotel.repository.RoomTypeRepository;
import com.hotello.modules.hotel.service.RoomTypeService;
import com.hotello.modules.partner.model.Partner;
import com.hotello.modules.partner.repository.PartnerRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomTypeServiceImpl implements RoomTypeService {

    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final PartnerRepository partnerRepository;
    private final com.hotello.modules.hotel.repository.RoomImageRepository roomImageRepository;
    private final com.hotello.modules.hotel.service.RoomAvailabilityService roomAvailabilityService;

    // Phương thức tiện ích để ánh xạ Entity sang DTO
    private RoomTypeResponseDTO mapToDTO(RoomType roomType) {
        // Find first primary image of any room belonging to this room type
        String imageUrl = roomImageRepository.findPrimaryImagesByRoomType(roomType.getId())
                .stream()
                .findFirst()
                .map(com.hotello.modules.hotel.model.RoomImage::getImageUrl)
                .orElse(null);

        return RoomTypeResponseDTO.builder()
                .id(roomType.getId())
                .partnerId(roomType.getPartner() != null ? roomType.getPartner().getId() : null)
                .partnerName(roomType.getPartner() != null ? roomType.getPartner().getPartnerName() : null)
                .typeName(roomType.getTypeName())
                .description(roomType.getDescription())
                .baseCapacity(roomType.getBaseCapacity())
                .maxCapacity(roomType.getMaxCapacity())
                .basePrice(roomType.getBasePrice())
                .price(roomType.getPrice())
                .availableRoomCount(roomTypeRepository.countAvailableRoomsInType(roomType.getId()))
                .totalRoomCount(roomTypeRepository.countRoomsInType(roomType.getId()))
                .imageUrl(imageUrl)
                .build();
    }

    // Phương thức tiện ích để lấy RoomType hoặc ném ngoại lệ
    private RoomType getRoomTypeOrThrow(Integer id) {
        return roomTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RoomType not found with ID: " + id));
    }

    private Partner getPartnerOrThrow(Integer partnerId) {
        return partnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found with ID: " + partnerId));
    }

    @Override
    @Transactional
    public Integer createRoomType(RoomTypeRequestDTO request) {
        // Validate partner exists
        Partner partner = getPartnerOrThrow(request.getPartnerId());

        RoomType roomType = RoomType.builder()
                .partner(partner)
                .typeName(request.getTypeName())
                .description(request.getDescription())
                .baseCapacity(request.getBaseCapacity())
                .maxCapacity(request.getMaxCapacity())
                .basePrice(request.getBasePrice())
                .price(request.getPrice())
                .build();

        return roomTypeRepository.save(roomType).getId();
    }

    @Override
    public RoomTypeResponseDTO getRoomTypeById(Integer id) {
        RoomType roomType = getRoomTypeOrThrow(id);
        return mapToDTO(roomType);
    }

    @Override
    @Transactional
    public void updateRoomType(Integer id, RoomTypeRequestDTO request) {
        if (id == null || id <= 0) {
            throw new InvalidDataException("RoomType ID must be greater than 0");
        }
        if (request == null) {
            throw new InvalidDataException("Request body cannot be null");
        }

        RoomType roomType = getRoomTypeOrThrow(id);

        // Update partner if changed
        if (request.getPartnerId() != null &&
                !request.getPartnerId().equals(roomType.getPartner().getId())) {
            Partner newPartner = getPartnerOrThrow(request.getPartnerId());
            roomType.setPartner(newPartner);
        }

        roomType.setTypeName(request.getTypeName());
        roomType.setDescription(request.getDescription());
        roomType.setBaseCapacity(request.getBaseCapacity());
        roomType.setMaxCapacity(request.getMaxCapacity());
        roomType.setBasePrice(request.getBasePrice());
        roomType.setPrice(request.getPrice());

        roomTypeRepository.save(roomType);
    }

    @Override
    @Transactional
    public void deleteRoomType(Integer id) {
        RoomType roomType = getRoomTypeOrThrow(id);

        // Check if any rooms are using this room type
        if (roomTypeRepository.countRoomsInType(id) > 0) {
            throw new InvalidDataException(
                    "Cannot delete RoomType ID " + id + ". Rooms are currently linked to this type.");
        }

        roomTypeRepository.delete(roomType);
    }

    @Override
    public PageResponse<List<RoomTypeResponseDTO>> getAllRoomTypes(Short capacity, int pageNo, int pageSize) {
        if (pageNo < 0) {
            throw new InvalidDataException("Page number cannot be negative");
        }
        if (pageSize <= 0) {
            throw new InvalidDataException("Page size must be greater than 0");
        }
        if (pageSize > 100) {
            log.warn("Page size {} exceeds maximum (100). Limiting to 100.", pageSize);
            pageSize = 100;
        }

        Specification<RoomType> spec = (root, query, cb) -> {
            if (capacity != null) {
                return cb.equal(root.get("baseCapacity"), capacity);
            }
            return cb.conjunction();
        };

        Page<RoomType> page = roomTypeRepository.findAll(spec, PageRequest.of(pageNo, pageSize));

        List<RoomTypeResponseDTO> dtos = page.getContent().stream().map(this::mapToDTO).toList();

        return PageResponse.<List<RoomTypeResponseDTO>>builder()
                .pageNo(page.getNumber())
                .pageSize(page.getSize())
                .totalPage(page.getTotalPages())
                .items(dtos)
                .build();
    }

    // ===== Tìm kiếm theo giá tiền =====
    @Override
    @Transactional(readOnly = true)
    public List<RoomTypeResponseDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice == null || maxPrice == null) {
            throw new InvalidDataException("Min price and max price cannot be null");
        }
        if (minPrice.compareTo(maxPrice) > 0) {
            throw new InvalidDataException("Min price cannot be greater than max price");
        }

        log.info("Finding room types in price range: {} - {}", minPrice, maxPrice);
        return roomTypeRepository.findByPriceRange(minPrice, maxPrice).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RoomTypeResponseDTO> findCheapestRoomType() {
        log.info("Finding cheapest room type");
        return roomTypeRepository.findCheapestRoomType().map(this::mapToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RoomTypeResponseDTO> findMostExpensiveRoomType() {
        log.info("Finding most expensive room type");
        return roomTypeRepository.findMostExpensiveRoomType().map(this::mapToDTO);
    }

    // ===== Tìm kiếm theo dung tích =====
    @Override
    @Transactional(readOnly = true)
    public List<RoomTypeResponseDTO> findByCapacity(Short capacity) {
        if (capacity == null || capacity <= 0) {
            throw new InvalidDataException("Capacity must be greater than 0");
        }

        log.info("Finding room types with capacity: {}", capacity);
        return roomTypeRepository.findByBaseCapacity(capacity.intValue()).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomTypeResponseDTO> findByCapacityGreaterOrEqual(Short minCapacity) {
        if (minCapacity == null || minCapacity <= 0) {
            throw new InvalidDataException("Minimum capacity must be greater than 0");
        }

        log.info("Finding room types with capacity >= {}", minCapacity);
        return roomTypeRepository.findByBaseCapacityGreaterThanEqual(minCapacity.intValue()).stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ===== Tìm kiếm theo kích thước - NOT IMPLEMENTED =====
    @Override
    @Transactional(readOnly = true)
    public List<RoomTypeResponseDTO> findByMinimumSize(BigDecimal minSize) {
        throw new UnsupportedOperationException("Size field removed from RoomType schema");
    }

    // ===== Tìm kiếm theo tên (Search) =====
    @Override
    @Transactional(readOnly = true)
    public List<RoomTypeResponseDTO> searchByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new InvalidDataException("Keyword cannot be empty");
        }

        log.info("Searching room types by keyword: {}", keyword);
        return roomTypeRepository.searchByKeyword(keyword).stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ===== Thống kê phòng =====
    @Override
    @Transactional(readOnly = true)
    public long countRoomsInType(Integer roomTypeId) {
        if (roomTypeId == null || roomTypeId <= 0) {
            throw new InvalidDataException("RoomType ID must be greater than 0");
        }
        return roomTypeRepository.countRoomsInType(roomTypeId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasRooms(Integer roomTypeId) {
        if (roomTypeId == null || roomTypeId <= 0) {
            throw new InvalidDataException("RoomType ID must be greater than 0");
        }
        return countRoomsInType(roomTypeId) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomTypeResponseDTO> findRoomTypesWithAvailableRooms() {
        log.info("Finding room types with available rooms");
        return roomTypeRepository.findRoomTypesWithRooms().stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomTypeResponseDTO> findRoomTypesWithoutRooms() {
        log.info("Finding room types without rooms (orphaned types)");
        return roomTypeRepository.findRoomTypesWithoutRooms().stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ===== Thống kê theo Partner =====
    @Override
    @Transactional(readOnly = true)
    public long countRoomTypesOfPartner(Integer partnerId) {
        if (partnerId == null || partnerId <= 0) {
            throw new InvalidDataException("Partner ID must be greater than 0");
        }
        log.info("Counting room types for partner {}", partnerId);
        return roomTypeRepository.countByPartner_Id(partnerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomTypeResponseDTO> getRoomTypesOfPartner(Integer partnerId) {
        if (partnerId == null || partnerId <= 0) {
            throw new InvalidDataException("Partner ID must be greater than 0");
        }
        log.info("Getting room types for partner {}", partnerId);
        return roomTypeRepository.findByPartner_Id(partnerId).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomTypeResponseDTO> getRoomTypesOfPartnerWithPricing(Integer partnerId, Integer guestCount,
            Integer nights) {
        if (partnerId == null || partnerId <= 0) {
            throw new InvalidDataException("Partner ID must be greater than 0");
        }

        int guests = (guestCount != null && guestCount > 0) ? guestCount : 2;
        int numNights = (nights != null && nights > 0) ? nights : 1;

        log.info("Getting room types for partner {} with pricing (guests: {}, nights: {})", partnerId, guests,
                numNights);

        return roomTypeRepository.findByPartner_Id(partnerId).stream()
                .map(roomType -> {
                    RoomTypeResponseDTO dto = mapToDTO(roomType);

                    // Calculate pricing
                    int roomsNeeded = roomAvailabilityService.calculateRoomsNeeded(roomType, guests);
                    BigDecimal totalPrice = roomAvailabilityService.calculateTotalPriceWithTax(roomType.getPrice(),
                            roomsNeeded, numNights);

                    dto.setTotalPriceWithTax(totalPrice);
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countPartnersProvidingType(Integer roomTypeId) {
        // No longer applicable - each room type belongs to one partner
        log.warn("countPartnersProvidingType is deprecated - always returns 1");
        return 1L;
    }

    // ===== Thống kê Room theo trạng thái =====
    @Override
    @Transactional(readOnly = true)
    public long countAvailableRoomsInType(Integer roomTypeId) {
        if (roomTypeId == null || roomTypeId <= 0) {
            throw new InvalidDataException("RoomType ID must be greater than 0");
        }
        log.info("Counting available rooms in room type {}", roomTypeId);
        return roomTypeRepository.countAvailableRoomsInType(roomTypeId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countBookedRoomsInType(Integer roomTypeId) {
        if (roomTypeId == null || roomTypeId <= 0) {
            throw new InvalidDataException("RoomType ID must be greater than 0");
        }
        log.info("Counting booked rooms in room type {}", roomTypeId);
        return roomTypeRepository.countBookedRoomsInType(roomTypeId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RoomTypeResponseDTO> findMostPopularRoomType() {
        log.info("Finding most popular room type (with most rooms)");
        return roomTypeRepository.findMostPopularRoomType().map(this::mapToDTO);
    }
}