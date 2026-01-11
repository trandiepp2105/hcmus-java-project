package com.hotello.modules.goong.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

/**
 * DTO for Goong Autocomplete API response
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoongAutocompleteResponse {

    private List<Prediction> predictions;
    private String status;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Prediction {
        private String description;

        @JsonProperty("place_id")
        private String placeId;

        @JsonProperty("structured_formatting")
        private StructuredFormatting structuredFormatting;

        private Compound compound;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StructuredFormatting {
        @JsonProperty("main_text")
        private String mainText;

        @JsonProperty("secondary_text")
        private String secondaryText;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Compound {
        private String district;
        private String commune;
        private String province;
    }
}
