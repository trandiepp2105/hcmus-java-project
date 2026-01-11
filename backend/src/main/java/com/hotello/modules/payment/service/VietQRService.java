package com.hotello.modules.payment.service;

import com.hotello.modules.payment.dto.request.VietQRRequest;
import com.hotello.modules.payment.dto.response.VietQRResponse;

/**
 * Service interface cho VietQR - tạo mã QR thanh toán theo chuẩn NAPAS
 */
public interface VietQRService {

    /**
     * Tạo mã QR thanh toán VietQR
     * 
     * @param request Thông tin thanh toán (amount, orderId, description)
     * @return VietQRResponse chứa URL hình ảnh QR và thông tin thanh toán
     */
    VietQRResponse generateQR(VietQRRequest request);

    /**
     * Tạo URL hình ảnh QR trực tiếp
     * 
     * @param amount  Số tiền (VND)
     * @param orderId Mã đơn hàng
     * @return URL hình ảnh QR code
     */
    String generateQRUrl(Long amount, String orderId);
}
