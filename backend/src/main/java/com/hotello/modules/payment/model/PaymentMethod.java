package com.hotello.modules.payment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity representing available payment methods
 * Stores different payment providers like Cash, MoMo, Bank, ZaloPay
 */
@Entity
@Table(name = "payment_method")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Tên hiển thị của phương thức thanh toán
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    // Mã nhà cung cấp: CASH, MOMO, BANK, ZALOPAY
    @Column(name = "provider", nullable = false, length = 50)
    private String provider;

    // Phương thức có đang hoạt động không
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    // Phương thức mặc định
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    // Thời điểm tạo
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
