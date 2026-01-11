package com.hotello.modules.payment.dto.response;

import com.hotello.common.constant.PaymentStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private Integer paymentId;
    private Integer bookingId;
    private Integer methodId;
    private String methodName; // Tên hiển thị của payment method
    private BigDecimal amount;
    private LocalDateTime paidAt;
    private PaymentStatus status;
}
