package com.hotello.modules.payment.controller;

import com.hotello.common.response.ApiResponse;
import com.hotello.modules.payment.dto.request.VietQRRequest;
import com.hotello.modules.payment.dto.response.VietQRResponse;
import com.hotello.modules.payment.service.VietQRService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller cho VietQR - tạo mã QR thanh toán
 * Base URL: /api/vietqr
 */
@RestController
@RequestMapping("/api/vietqr")
@RequiredArgsConstructor
@Tag(name = "VietQR Payment", description = "APIs tạo mã QR thanh toán theo chuẩn VietQR (NAPAS)")
public class VietQRController {

    private final VietQRService vietQRService;

    /**
     * Tạo mã QR thanh toán
     * 
     * @param request Thông tin thanh toán (amount, orderId, description)
     * @return Response chứa URL hình ảnh QR và thông tin thanh toán
     */
    @Operation(summary = "Tạo mã QR thanh toán", description = "Tạo mã QR VietQR để khách hàng quét thanh toán. " +
            "URL trả về có thể dùng trực tiếp trong thẻ <img> hoặc hiển thị trên app.")
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<VietQRResponse>> generateQR(
            @Valid @RequestBody VietQRRequest request) {
        VietQRResponse response = vietQRService.generateQR(request);
        return ResponseEntity.ok(ApiResponse.success(response, "QR code generated successfully"));
    }

    /**
     * Tạo URL hình ảnh QR nhanh (không cần body phức tạp)
     * 
     * @param amount  Số tiền (VND)
     * @param orderId Mã đơn hàng
     * @return URL hình ảnh QR
     */
    @Operation(summary = "Tạo URL QR nhanh", description = "Tạo URL hình ảnh QR đơn giản với amount và orderId")
    @GetMapping("/quick")
    public ResponseEntity<ApiResponse<String>> quickGenerateQR(
            @RequestParam Long amount,
            @RequestParam String orderId) {
        String qrUrl = vietQRService.generateQRUrl(amount, orderId);
        return ResponseEntity.ok(ApiResponse.success(qrUrl, "QR URL generated successfully"));
    }
}
