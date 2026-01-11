package com.hotello.modules.partner.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Request DTO for creating a new partner
 * Address information is provided via Goong.io place_id or direct fields
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerCreateRequest {

    @NotBlank(message = "Partner name is required")
    @Size(min = 2, max = 100, message = "Partner name must be between 2 and 100 characters")
    @Schema(example = "Hotel Pro Vip", description = "Hotel partner name")
    private String partnerName;

    @Schema(example = "Top 1 hotel", description = "Description about the hotel partner")
    private String description;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid format")
    @Schema(example = "example@hotello.com", description = "Unique email address for assigning to the partner")
    private String contactEmail;

    @NotBlank(message = "Contact phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Contact phone number must be 10 digits")
    @Schema(example = "0343874834", description = "Hotel partner's 10-digit phone number")
    private String contactPhone;

    // ==================== Address Fields (from Goong.io) ====================

    @Schema(example = "123 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP.HCM", description = "Full formatted address from Goong.io")
    private String fullAddress;

    @Schema(example = "ChIJN1t_tDeuEmsRUsoyG83frY4", description = "Goong place ID - use this to auto-fill address details")
    private String placeId;

    @Schema(example = "10.7731", description = "Latitude coordinate")
    private Double latitude;

    @Schema(example = "106.7030", description = "Longitude coordinate")
    private Double longitude;

    @Schema(example = "Thành phố Hồ Chí Minh", description = "Province/City name")
    private String province;

    @Schema(example = "Quận 1", description = "District name")
    private String district;

    @Schema(example = "Phường Bến Nghé", description = "Ward/Commune name")
    private String ward;
}
