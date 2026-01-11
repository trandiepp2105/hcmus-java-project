package com.hotello.modules.goong.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

/**
 * DTO for Goong Place Detail API response
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoongPlaceDetailResponse {

    private Result result;
    private String status;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Result {
        @JsonProperty("place_id")
        private String placeId;

        @JsonProperty("formatted_address")
        private String formattedAddress;

        private Geometry geometry;

        private String name;

        private Compound compound;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Geometry {
        private Location location;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Location {
        private Double lat;
        private Double lng;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Compound {
        private String district;
        private String commune;
        private String province;
    }
}
