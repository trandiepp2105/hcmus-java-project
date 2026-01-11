package com.hotello.modules.partner.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Request DTO for adding staff to a partner
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerStaffRequest {

    @NotNull(message = "User ID is required")
    @Min(value = 1, message = "User ID must be positive")
    @Schema(example = "1", description = "ID of the user to add as staff")
    private Integer userId;

    @Schema(example = "Receptionist", description = "Staff position/role at the hotel")
    private String position;
}
