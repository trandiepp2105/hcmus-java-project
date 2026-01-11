package com.hotello.modules.partner.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

/**
 * Response DTO for partner staff information
 */
@Data
@Builder
public class PartnerStaffResponse {

    private Integer partnerId;
    private String partnerName;

    private Integer userId;
    private String userEmail;
    private String userFullName;

    private String position;
    private LocalDate joinedAt;
}
