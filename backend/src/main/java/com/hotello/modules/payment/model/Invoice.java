package com.hotello.modules.payment.model;

import com.hotello.modules.booking.model.Booking;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing invoices
 * Generated after successful payment
 */
@Entity
@Table(name = "invoice")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Liên kết với booking
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    // Liên kết với payment
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    // Ngày xuất hóa đơn
    @Column(name = "issue_date", nullable = false)
    private LocalDateTime issueDate;

    // Tổng tiền
    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    // Thuế
    @Column(name = "tax", precision = 12, scale = 2)
    private BigDecimal tax;

    // Link file PDF hóa đơn
    @Column(name = "file_url", length = 500)
    private String fileUrl;
}
