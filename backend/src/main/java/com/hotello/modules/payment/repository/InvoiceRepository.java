package com.hotello.modules.payment.repository;

import com.hotello.modules.payment.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Invoice entity
 * Manages invoice records for successful payments
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {

    /**
     * Find invoice by booking ID
     */
    Optional<Invoice> findByBooking_Id(Integer bookingId);

    /**
     * Find invoice by payment ID
     */
    Optional<Invoice> findByPayment_Id(Integer paymentId);

    /**
     * Find all invoices for a specific booking
     */
    List<Invoice> findAllByBooking_Id(Integer bookingId);
}
