package com.hotello.modules.payment.model;

import com.hotello.common.constant.RefundStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing refund requests
 * Handles payment refunds with tracking
 */
@Entity
@Table(name = "refund")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Liên kết với payment được hoàn tiền
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    // Số tiền hoàn
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    // Lý do hoàn tiền
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    // Trạng thái: PENDING, PROCESSED, FAILED
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RefundStatus status = RefundStatus.PENDING;

    // Thời điểm tạo yêu cầu hoàn tiền
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
