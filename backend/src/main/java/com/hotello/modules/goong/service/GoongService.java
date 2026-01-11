package com.hotello.modules.goong.service;

import com.hotello.config.GoongConfig;
import com.hotello.modules.goong.dto.*;
import com.hotello.modules.partner.repository.PartnerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for integrating with Goong.io Maps API
 * Provides address autocomplete, geocoding, and place details functionality
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GoongService {

    private final RestTemplate restTemplate;
    private final GoongConfig goongConfig;
    private final PartnerRepository partnerRepository;

    /**
     * Get address autocomplete suggestions based on user input
     * 
     * @param input User's input text
     * @param limit Maximum number of suggestions (default: 5)
     * @return List of address suggestions
     */
    public List<AddressSuggestion> autocomplete(String input, Integer limit) {
        if (input == null || input.trim().length() < 2) {
            return Collections.emptyList();
        }

        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(goongConfig.getBaseUrl())
                    .path("/Place/AutoComplete")
                    .queryParam("api_key", goongConfig.getApiKey())
                    .queryParam("input", input.trim())
                    .queryParam("limit", limit != null ? limit : 5)
                    .encode() // Properly encode Vietnamese characters
                    .build()
                    .toUri();

            log.debug("Calling Goong Autocomplete API: {}", uri);

            GoongAutocompleteResponse response = restTemplate.getForObject(uri, GoongAutocompleteResponse.class);

            if (response == null || response.getPredictions() == null) {
                log.warn("Empty response from Goong Autocomplete API");
                return Collections.emptyList();
            }

            return response.getPredictions().stream()
                    .map(this::mapToAddressSuggestion)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error calling Goong Autocomplete API: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * Get detailed place information by place ID
     * 
     * @param placeId Goong place ID
     * @return PlaceDetail with coordinates and full address
     */
    public PlaceDetail getPlaceDetail(String placeId) {
        if (placeId == null || placeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Place ID cannot be empty");
        }

        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(goongConfig.getBaseUrl())
                    .path("/Place/Detail")
                    .queryParam("api_key", goongConfig.getApiKey())
                    .queryParam("place_id", placeId)
                    .build()
                    .toUri();

            log.debug("Calling Goong Place Detail API: {}", uri);

            GoongPlaceDetailResponse response = restTemplate.getForObject(uri, GoongPlaceDetailResponse.class);

            if (response == null || response.getResult() == null) {
                log.warn("Empty response from Goong Place Detail API for placeId: {}", placeId);
                return null;
            }

            return mapToPlaceDetail(response.getResult());

        } catch (Exception e) {
            log.error("Error calling Goong Place Detail API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get place details from Goong API", e);
        }
    }

    /**
     * Geocode an address to get coordinates
     * 
     * @param address Address string to geocode
     * @return PlaceDetail with coordinates
     */
    public PlaceDetail geocode(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be empty");
        }

        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(goongConfig.getBaseUrl())
                    .path("/Geocode")
                    .queryParam("api_key", goongConfig.getApiKey())
                    .queryParam("address", address.trim())
                    .build()
                    .toUri();

            log.debug("Calling Goong Geocoding API: {}", uri);

            GoongGeocodingResponse response = restTemplate.getForObject(uri, GoongGeocodingResponse.class);

            if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
                log.warn("Empty response from Goong Geocoding API for address: {}", address);
                return null;
            }

            // Return the first (most relevant) result
            GoongGeocodingResponse.Result result = response.getResults().get(0);
            return mapGeocodingToPlaceDetail(result);

        } catch (Exception e) {
            log.error("Error calling Goong Geocoding API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to geocode address with Goong API", e);
        }
    }

    /**
     * Reverse geocode coordinates to get address
     * 
     * @param latitude  Latitude
     * @param longitude Longitude
     * @return PlaceDetail with address information
     */
    public PlaceDetail reverseGeocode(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException("Latitude and longitude are required");
        }

        try {
            String latlng = latitude + "," + longitude;

            URI uri = UriComponentsBuilder.fromHttpUrl(goongConfig.getBaseUrl())
                    .path("/Geocode")
                    .queryParam("api_key", goongConfig.getApiKey())
                    .queryParam("latlng", latlng)
                    .build()
                    .toUri();

            log.debug("Calling Goong Reverse Geocoding API: {}", uri);

            GoongGeocodingResponse response = restTemplate.getForObject(uri, GoongGeocodingResponse.class);

            if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
                log.warn("Empty response from Goong Reverse Geocoding API for: {}", latlng);
                return null;
            }

            GoongGeocodingResponse.Result result = response.getResults().get(0);
            PlaceDetail detail = mapGeocodingToPlaceDetail(result);
            // Override with exact coordinates
            detail.setLatitude(latitude);
            detail.setLongitude(longitude);
            return detail;

        } catch (Exception e) {
            log.error("Error calling Goong Reverse Geocoding API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to reverse geocode with Goong API", e);
        }
    }

    // ==================== Private Helper Methods ====================

    private AddressSuggestion mapToAddressSuggestion(GoongAutocompleteResponse.Prediction prediction) {
        AddressSuggestion.AddressSuggestionBuilder builder = AddressSuggestion.builder()
                .placeId(prediction.getPlaceId())
                .description(prediction.getDescription());

        if (prediction.getStructuredFormatting() != null) {
            builder.mainText(prediction.getStructuredFormatting().getMainText())
                    .secondaryText(prediction.getStructuredFormatting().getSecondaryText());
        }

        String provinceName = null;
        if (prediction.getCompound() != null) {
            provinceName = prediction.getCompound().getProvince();
            builder.province(provinceName)
                    .district(prediction.getCompound().getDistrict())
                    .commune(prediction.getCompound().getCommune());
        }

        // Count hotels/partners in this province
        if (provinceName != null && !provinceName.isEmpty()) {
            try {
                long hotelCount = partnerRepository.countByProvinceContainingIgnoreCase(provinceName);
                builder.hotelCount(hotelCount);
                log.debug("Found {} hotels in province: {}", hotelCount, provinceName);
            } catch (Exception e) {
                log.warn("Failed to count hotels for province {}: {}", provinceName, e.getMessage());
                builder.hotelCount(0L);
            }
        } else {
            builder.hotelCount(0L);
        }

        return builder.build();
    }

    private PlaceDetail mapToPlaceDetail(GoongPlaceDetailResponse.Result result) {
        PlaceDetail.PlaceDetailBuilder builder = PlaceDetail.builder()
                .placeId(result.getPlaceId())
                .formattedAddress(result.getFormattedAddress())
                .name(result.getName());

        if (result.getGeometry() != null && result.getGeometry().getLocation() != null) {
            builder.latitude(result.getGeometry().getLocation().getLat())
                    .longitude(result.getGeometry().getLocation().getLng());
        }

        if (result.getCompound() != null) {
            builder.province(result.getCompound().getProvince())
                    .district(result.getCompound().getDistrict())
                    .commune(result.getCompound().getCommune());
        }

        return builder.build();
    }

    private PlaceDetail mapGeocodingToPlaceDetail(GoongGeocodingResponse.Result result) {
        PlaceDetail.PlaceDetailBuilder builder = PlaceDetail.builder()
                .placeId(result.getPlaceId())
                .formattedAddress(result.getFormattedAddress());

        if (result.getGeometry() != null && result.getGeometry().getLocation() != null) {
            builder.latitude(result.getGeometry().getLocation().getLat())
                    .longitude(result.getGeometry().getLocation().getLng());
        }

        if (result.getCompound() != null) {
            builder.province(result.getCompound().getProvince())
                    .district(result.getCompound().getDistrict())
                    .commune(result.getCompound().getCommune());
        }

        return builder.build();
    }
}
