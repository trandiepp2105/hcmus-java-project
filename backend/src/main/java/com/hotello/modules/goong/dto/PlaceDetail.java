package com.hotello.modules.goong.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO containing detailed place information including coordinates
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceDetail {

    /**
     * Goong place ID
     */
    private String placeId;

    /**
     * Full formatted address
     */
    private String formattedAddress;

    /**
     * Place name
     */
    private String name;

    /**
     * Latitude coordinate
     */
    private Double latitude;

    /**
     * Longitude coordinate
     */
    private Double longitude;

    /**
     * Province name
     */
    private String province;

    /**
     * District name
     */
    private String district;

    /**
     * Commune/Ward name
     */
    private String commune;
}
