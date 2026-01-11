package com.hotello.modules.payment.service;

import com.hotello.modules.payment.dto.request.PaymentRequest;
import com.hotello.modules.payment.dto.response.PaymentResponse;
import com.hotello.common.constant.PaymentMethod;
import com.hotello.common.constant.PaymentStatus;

import java.time.LocalDate;
import java.util.List;

public interface PaymentService {

    /**
     * Tạo payment mới (tạo bản ghi thanh toán)
     * Tự động gán status = "Pending" và paymentDate = now nếu không cung cấp
     * Payment sẽ được liên kết với booking qua paymentId
     * 
     * @param request PaymentRequest chứa thông tin (method, amount, status,
     *                paymentDate)
     * @return PaymentResponse chứa thông tin payment vừa tạo (bao gồm paymentId)
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ
     */
    PaymentResponse createPayment(PaymentRequest request);

    /**
     * Lấy thông tin chi tiết của một payment theo ID
     * 
     * @param paymentId ID của payment cần lấy
     * @return PaymentResponse chứa đầy đủ thông tin thanh toán
     * @throws IllegalArgumentException nếu không tìm thấy payment
     */
    PaymentResponse getPaymentById(Integer paymentId);

    /**
     * Lấy danh sách tất cả payments với các filter tùy chọn
     * Có thể filter theo trạng thái, phương thức, hoặc ngày thanh toán
     * Có thể kết hợp nhiều filter: ví dụ status="Completed" và method="Credit Card"
     * 
     * @param status Trạng thái thanh toán (Pending, Completed, Failed, Refunded) -
     *               optional
     * @param method Phương thức thanh toán (Credit Card, Bank Transfer, etc.) -
     *               optional
     * @param date   Ngày thanh toán - optional (dùng cho report doanh thu theo
     *               ngày)
     * @return List các PaymentResponse thỏa mãn điều kiện
     */
    List<PaymentResponse> getAllPayments(PaymentStatus status, PaymentMethod method, LocalDate date);

    /**
     * Cập nhật thông tin payment (partial update)
     * Chỉ cập nhật các field không null trong request
     * Thường dùng để update status: Pending -> Completed/Failed
     * 
     * @param paymentId ID của payment cần update
     * @param request   PaymentRequest chứa dữ liệu mới
     * @return PaymentResponse với thông tin đã cập nhật
     * @throws IllegalArgumentException nếu không tìm thấy payment
     */
    PaymentResponse updatePayment(Integer paymentId, PaymentRequest request);

    /**
     * Xóa payment khỏi hệ thống
     * CHÚ Ý: Trong thực tế KHÔNG NÊN xóa payment đã Completed
     * Nên update status="Refunded" thay vì xóa
     * 
     * @param paymentId ID của payment cần xóa
     * @throws IllegalArgumentException nếu không tìm thấy payment
     */
    void deletePayment(Integer paymentId);
}
