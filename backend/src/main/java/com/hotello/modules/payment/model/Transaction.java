package com.hotello.modules.payment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity representing payment gateway transactions
 * Logs external transaction IDs and provider responses
 */
@Entity
@Table(name = "transaction")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Mã giao dịch từ bên thứ 3 (VNPay, MoMo, ZaloPay, etc)
    @Column(name = "transaction_id", length = 255)
    private String transactionId;

    // Liên kết với payment
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    // Dữ liệu JSON trả về từ cổng thanh toán
    @Column(name = "provider_response", columnDefinition = "JSON")
    private String providerResponse;

    // Thời điểm tạo transaction
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
