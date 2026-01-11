package com.hotello.modules.booking.model;

import com.hotello.modules.hotel.model.Room;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity đại diện cho bảng booking_item trong database
 * Lưu trữ chi tiết từng phòng trong một booking
 * Một booking có thể có nhiều booking items (nhiều phòng khác nhau)
 */
@Entity
@Table(name = "booking_item")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingItem {

    // ID tự động tăng của booking item
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Quan hệ Many-to-One với Booking (nhiều items thuộc 1 booking)
    // LAZY loading: chỉ load khi cần thiết để tối ưu performance
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    // Quan hệ Many-to-One với Room (nhiều booking items có thể đặt cùng 1 phòng)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    // Ngày check-in (không được null)
    @Column(name = "check_in", nullable = false)
    private LocalDate checkIn;

    // Ngày check-out (không được null, phải sau check-in)
    @Column(name = "check_out", nullable = false)
    private LocalDate checkOut;

    // Số lượng phòng đặt (không được null, phải >= 1, mặc định 1)
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    // Giá tiền cho item này (không được null, phải >= 0)
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    // Yêu cầu đặc biệt từ khách
    @Column(name = "special_requests", columnDefinition = "TEXT")
    private String specialRequests;
}
