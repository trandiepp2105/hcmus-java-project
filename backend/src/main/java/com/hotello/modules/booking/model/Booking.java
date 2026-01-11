package com.hotello.modules.booking.model;

import com.hotello.modules.user.model.User;
import com.hotello.modules.partner.model.Partner;
import com.hotello.modules.payment.model.Payment;
import com.hotello.modules.payment.model.Coupon;
import com.hotello.common.constant.BookingStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity đại diện cho bảng booking trong database
 * Lưu trữ thông tin đặt phòng của khách hàng
 */
@Entity
@Table(name = "booking")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    // ID tự động tăng của booking
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Mã đặt chỗ (tự động sinh, 10 ký tự số)
    @Column(name = "booking_code", nullable = false, length = 10, unique = true)
    private String bookingCode;

    // Quan hệ Many-to-One với User (nhiều booking thuộc về 1 user)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Quan hệ Many-to-One với Partner (nhiều booking thuộc về 1 khách sạn)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;

    // Quan hệ Many-to-One với Coupon (có thể null nếu không dùng)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id")
    private Coupon coupon;

    // Danh sách booking items
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<BookingItem> items;

    // Ngày giờ đặt phòng (không được null)
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    // Tổng số tiền (không được null, phải >= 0)
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    // Trạng thái booking: UNPAID (thanh toán tại KS), PAID (thanh toán online),
    // CHECKED_IN (đã nhận phòng), CANCELLED, COMPLETED (đã checkout)
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BookingStatus status = BookingStatus.UNPAID;

    // Thông tin khách hàng
    @Column(name = "guest_name", length = 100)
    private String guestName;

    @Column(name = "guest_phone", length = 20)
    private String guestPhone;

    @Column(name = "guest_email", length = 255)
    private String guestEmail;
}
