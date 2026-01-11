package com.hotello.modules.booking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.*;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO response cho Booking Item (chi tiết phòng trong đơn đặt)
 * Trả về thông tin chi tiết một phòng/dịch vụ trong booking
 * Một booking có thể có nhiều booking items (nhiều phòng khác nhau)
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingItemResponse {

    /** ID duy nhất của booking item (Primary Key) */
    private Integer orderItemId;

    /** ID phòng được đặt */
    private Integer roomId;

    /** Ngày check-in */
    private LocalDate checkIn;

    /** Ngày check-out */
    private LocalDate checkOut;

    /** Số lượng phòng đặt (mặc định 1) */
    private Integer quantity;

    /** Giá tiền cho item này */
    private BigDecimal price;

    /** Yêu cầu đặc biệt từ khách */
    private String specialRequests;

    /** Tên loại phòng */
    private String roomTypeName;
}
