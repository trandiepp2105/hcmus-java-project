package com.hotello.modules.booking.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PriceCalculationRequest {
    private Integer roomTypeId;
    private Boolean hasInsurance;
    private Boolean hasRefund;

    // Optional context info (not used for base price lookup anymore)
    private String roomName;
    private String checkInDate;
    private String checkOutDate;
    private Integer nights;

    public Boolean getHasInsurance() {
        return hasInsurance;
    }
}
