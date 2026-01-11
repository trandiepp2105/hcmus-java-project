package com.hotello.modules.payment.controller;

import com.hotello.modules.payment.dto.request.PaymentRequest;
import com.hotello.modules.payment.dto.response.PaymentResponse;
import com.hotello.modules.payment.service.PaymentService;
import com.hotello.common.response.ApiResponse;
import com.hotello.common.constant.PaymentMethod;
import com.hotello.common.constant.PaymentStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller cho quản lý Payment (thanh toán)
 * Base URL: /payment
 * 
 * Quản lý thông tin thanh toán cho các booking
 * Hỗ trợ nhiều phương thức: Credit Card, PayPal, Bank Transfer, etc.
 */
@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
@Tag(name = "Payment Management", description = "APIs quản lý thanh toán cho booking")
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Lấy danh sách thanh toán (có thể lọc theo trạng thái, phương thức, ngày)
     * 
     * @param status Trạng thái: Pending, Completed, Failed, Refunded (optional)
     * @param method Phương thức: Credit Card, PayPal, Bank Transfer, etc.
     *               (optional)
     * @param date   Ngày thanh toán (optional)
     * @return Danh sách thanh toán
     */
    @Operation(summary = "Lấy danh sách thanh toán", description = "Trả về tất cả payments, có thể lọc theo trạng thái, phương thức thanh toán hoặc ngày")
    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments(
            @Parameter(description = "Trạng thái: PENDING, COMPLETED, FAILED, REFUNDED") @RequestParam(required = false) PaymentStatus status,
            @Parameter(description = "Phương thức: CREDIT_CARD, BANK_TRANSFER, CASH, E_WALLET") @RequestParam(required = false) PaymentMethod method,
            @Parameter(description = "Ngày thanh toán") @RequestParam(required = false) LocalDate date) {
        List<PaymentResponse> response = paymentService.getAllPayments(status, method, date);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Lấy thông tin thanh toán theo ID
     * 
     * @param id ID thanh toán cần lấy
     * @return Thông tin thanh toán
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Lấy thanh toán theo ID", description = "Trả về thông tin chi tiết của một payment")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            @Parameter(description = "ID của payment", required = true) @PathVariable Integer id) {
        PaymentResponse response = paymentService.getPaymentById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Tạo thanh toán mới
     * 
     * @param request Dữ liệu thanh toán (method, amount, status, paymentDate)
     * @return Thanh toán vừa tạo với HTTP 201 CREATED
     */
    @Operation(summary = "Tạo thanh toán", description = "Tạo bản ghi thanh toán mới (tự động set status=Pending, paymentDate=now nếu null)")
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Thông tin thanh toán (method, amount)") @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Payment created successfully"));
    }

    /**
     * Cập nhật thanh toán (thường để thay đổi trạng thái)
     * 
     * @param id      ID thanh toán cần cập nhật
     * @param request Dữ liệu mới (các field null sẽ không đổi)
     * @return Thanh toán đã cập nhật
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Cập nhật thanh toán", description = "Cập nhật thông tin payment (partial update - chỉ update các field không null)")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePayment(
            @PathVariable Integer id,
            @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.updatePayment(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Payment updated successfully"));
    }

    /**
     * Xóa thanh toán
     * CHÚ Ý: Không nên xóa các thanh toán đã Completed trong production
     * 
     * @param id ID thanh toán cần xóa
     * @return Thông báo xóa thành công
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Xóa thanh toán", description = "Xóa một payment khỏi hệ thống (chỉ dùng cho testing/development)")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePayment(@PathVariable Integer id) {
        paymentService.deletePayment(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Payment deleted successfully"));
    }
}
