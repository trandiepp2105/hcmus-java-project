package com.hotello.modules.booking.dto.response;

import com.hotello.common.constant.HistoryAction;
import com.hotello.common.constant.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import lombok.*;

/**
 * DTO response cho History (lịch sử thay đổi booking)
 * Trả về thông tin audit log của các hành động đã thực hiện trên booking
 * Dùng để tracking và theo dõi lịch sử: Created, Updated, Cancelled, Confirmed,
 * etc.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoryResponse {
    /** ID duy nhất của bản ghi lịch sử (Primary Key) */
    private Integer historyId;

    /** ID của booking mà lịch sử này thuộc về */
    private Integer bookingId;

    /**
     * Loại hành động đã thực hiện
     * Các giá trị: CREATED, UPDATED, CONFIRMED, CANCELLED, COMPLETED,
     * CHECKED_IN, CHECKED_OUT, PAYMENT_RECEIVED, REFUND_PROCESSED
     */
    private HistoryAction action;

    /**
     * Trạng thái của booking sau khi thực hiện action
     * Giá trị: PENDING, CONFIRMED, CANCELLED, COMPLETED
     */
    private BookingStatus status;

    /** Ghi chú chi tiết về hành động (có thể null) */
    private String note;

    /** Thời gian thực hiện hành động */
    private LocalDateTime createdAt;
}