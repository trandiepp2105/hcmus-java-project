package com.hotello.modules.payment.repository;

import com.hotello.modules.payment.model.Payment;
import com.hotello.common.constant.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Payment entity
 * Handles payment records with booking and payment method relationships
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    /**
     * Find all payments by status
     */
    List<Payment> findByStatus(PaymentStatus status);

    /**
     * Find payment by booking ID
     */
    Optional<Payment> findByBooking_Id(Integer bookingId);

    /**
     * Find all payments for a specific booking
     */
    List<Payment> findAllByBooking_Id(Integer bookingId);

    /**
     * Find all payments using a specific payment method
     */
    List<Payment> findByPaymentMethod_Id(Integer methodId);

    /**
     * Find payments within date range
     */
    List<Payment> findByPaidAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find by status and payment method
     */
    List<Payment> findByStatusAndPaymentMethod_Id(PaymentStatus status, Integer methodId);
}
