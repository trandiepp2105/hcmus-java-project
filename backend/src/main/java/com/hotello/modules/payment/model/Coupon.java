package com.hotello.modules.payment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity đại diện cho bảng coupon trong database
 * Lưu trữ thông tin mã giảm giá với các quy tắc áp dụng
 * Mỗi coupon có code unique và có thể áp dụng cho nhiều booking
 */
@Entity
@Table(name = "coupon")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    // Loại giảm giá: PERCENTAGE hoặc FIXED
    @Column(name = "discount_type", nullable = false, length = 20)
    private String discountType;

    // Giá trị giảm (% nếu PERCENTAGE, số tiền nếu FIXED)
    @Column(name = "discount_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountValue;

    // Giá trị đơn hàng tối thiểu để áp dụng coupon
    @Column(name = "min_order_value", precision = 12, scale = 2)
    private BigDecimal minOrderValue;

    // Số tiền giảm tối đa (cho PERCENTAGE)
    @Column(name = "max_discount", precision = 12, scale = 2)
    private BigDecimal maxDiscount;

    // Số lần tối đa có thể sử dụng coupon (null = không giới hạn)
    @Column(name = "usage_limit")
    private Integer usageLimit;

    // Số lần đã sử dụng
    @Column(name = "used_count", nullable = false)
    private Integer usedCount = 0;

    // Ngày bắt đầu hiệu lực
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    // Ngày kết thúc hiệu lực
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    // Trạng thái active/inactive
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    // Thời điểm tạo coupon
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
