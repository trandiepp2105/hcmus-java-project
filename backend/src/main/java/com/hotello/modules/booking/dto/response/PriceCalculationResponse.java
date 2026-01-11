package com.hotello.modules.booking.dto.response;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceCalculationResponse {
    private Long totalPrice;
    private Long basePrice;
    private Long taxAndFees;
    private Long insurancePrice;
    private Long refundPrice;
    private Long discount;
}
