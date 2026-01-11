package com.hotello.modules.payment.repository;

import com.hotello.common.constant.RefundStatus;
import com.hotello.modules.payment.model.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Refund entity
 * Handles refund request records
 */
@Repository
public interface RefundRepository extends JpaRepository<Refund, Integer> {

    /**
     * Find all refunds for a specific payment
     */
    List<Refund> findByPayment_Id(Integer paymentId);

    /**
     * Find refunds by status
     */
    List<Refund> findByStatus(RefundStatus status);

    /**
     * Find pending refunds
     */
    List<Refund> findByStatusOrderByCreatedAtAsc(RefundStatus status);
}
