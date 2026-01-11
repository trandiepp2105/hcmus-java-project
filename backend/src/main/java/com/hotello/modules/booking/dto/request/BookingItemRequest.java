package com.hotello.modules.booking.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO nhận dữ liệu từ client để tạo/cập nhật booking item
 * Booking item là chi tiết phòng trong một đơn đặt phòng
 * Ví dụ: Booking #101 có thể gồm 2 phòng Standard + 1 phòng Deluxe
 */
@Getter
@Setter
public class BookingItemRequest {

    // ID của booking mà item này thuộc về (không được null)
    @NotNull(message = "Booking ID is required")
    private Integer bookingId;

    // ID của phòng được đặt (không được null)
    @NotNull(message = "Room ID is required")
    private Integer roomId;

    // Ngày check-in (không được null, phải là ngày trong tương lai)
    @NotNull(message = "Check-in date is required")
    @Future(message = "Check-in must be in the future")
    private LocalDate checkIn;

    // Ngày check-out (không được null, phải sau ngày check-in)
    @NotNull(message = "Check-out date is required")
    private LocalDate checkOut;

    // Số lượng phòng đặt (tối thiểu 1, mặc định 1 nếu không cung cấp)
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity = 1;

    // Giá phòng (không được null, phải lớn hơn 0)
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    // Yêu cầu đặc biệt từ khách (tùy chọn)
    @Size(max = 5000, message = "Special requests must not exceed 5000 characters")
    private String specialRequests;
}
