package com.hotello.modules.goong.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Simplified response DTO for address autocomplete suggestions
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressSuggestion {

    /**
     * Goong place ID - used to get detailed info
     */
    private String placeId;

    /**
     * Full address description
     */
    private String description;

    /**
     * Main text (e.g., street name, place name)
     */
    private String mainText;

    /**
     * Secondary text (e.g., district, province)
     */
    private String secondaryText;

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

    /**
     * Number of hotels/partners in this location
     */
    private Long hotelCount;
}
