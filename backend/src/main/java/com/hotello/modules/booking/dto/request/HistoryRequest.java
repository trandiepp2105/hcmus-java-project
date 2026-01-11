package com.hotello.modules.booking.dto.request;

import com.hotello.common.constant.HistoryAction;
import com.hotello.common.constant.BookingStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * DTO request cho việc tạo hoặc cập nhật history record
 * Lưu trữ thông tin về các hành động/thay đổi trên booking
 * 
 * Các action chuẩn:
 * - CREATED: Booking được tạo mới
 * - UPDATED: Booking được cập nhật thông tin
 * - CONFIRMED: Booking được xác nhận
 * - CANCELLED: Booking bị hủy
 * - COMPLETED: Booking đã hoàn thành
 * - CHECKED_IN: Khách đã check-in
 * - CHECKED_OUT: Khách đã check-out
 * - PAYMENT_RECEIVED: Thanh toán đã nhận
 * - PAYMENT_REFUNDED: Thanh toán đã hoàn trả
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoryRequest {

    @NotNull(message = "Booking ID is required")
    private Integer bookingId;

    /**
     * Loại hành động được thực hiện
     * Các giá trị: CREATED, UPDATED, CONFIRMED, CANCELLED, COMPLETED,
     * CHECKED_IN, CHECKED_OUT, PAYMENT_RECEIVED, REFUND_PROCESSED
     */
    @NotNull(message = "Action is required")
    private HistoryAction action;

    /**
     * Trạng thái của booking sau khi thực hiện action
     * Các giá trị: PENDING, CONFIRMED, CANCELLED, COMPLETED
     * Nếu không cung cấp, sẽ lấy trạng thái hiện tại của booking
     */
    private BookingStatus status;

    /**
     * Ghi chú chi tiết về hành động (optional)
     * Giới hạn 1000 ký tự để tránh lưu trữ quá lớn
     */
    @Size(max = 1000, message = "Note must not exceed 1000 characters")
    private String note;

    private LocalDateTime createdAt;
}
