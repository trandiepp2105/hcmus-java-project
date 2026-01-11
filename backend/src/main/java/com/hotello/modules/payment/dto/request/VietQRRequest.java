package com.hotello.modules.payment.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO để tạo mã QR VietQR
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VietQRRequest {

    /**
     * Số tiền cần thanh toán (VND)
     */
    @NotNull(message = "Amount is required")
    @Min(value = 1000, message = "Amount must be at least 1000 VND")
    private Long amount;

    /**
     * Mã đơn hàng / mã booking
     */
    @NotNull(message = "Order ID is required")
    private String orderId;

    /**
     * Nội dung thanh toán (tùy chọn)
     * Nếu không cung cấp, sẽ tự động tạo từ orderId
     */
    private String description;
}
