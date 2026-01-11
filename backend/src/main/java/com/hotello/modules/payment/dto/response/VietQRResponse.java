package com.hotello.modules.payment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO chứa thông tin mã QR VietQR đã tạo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VietQRResponse {

    /**
     * URL hình ảnh QR code (có thể dùng trực tiếp trong <img src="">)
     */
    private String qrUrl;

    /**
     * Mã ngân hàng nhận tiền
     */
    private String bankId;

    /**
     * Tên ngân hàng (hiển thị cho user)
     */
    private String bankName;

    /**
     * Số tài khoản nhận tiền
     */
    private String accountNo;

    /**
     * Tên chủ tài khoản
     */
    private String accountName;

    /**
     * Số tiền cần thanh toán (VND)
     */
    private Long amount;

    /**
     * Nội dung chuyển khoản
     */
    private String description;
}
