package com.hotello.modules.payment.repository;

import com.hotello.modules.payment.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Transaction entity
 * Handles payment gateway transaction logs
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    /**
     * Find transaction by external transaction ID
     */
    Optional<Transaction> findByTransactionId(String transactionId);

    /**
     * Find all transactions for a specific payment
     */
    List<Transaction> findByPayment_Id(Integer paymentId);

    /**
     * Check if transaction ID exists
     */
    boolean existsByTransactionId(String transactionId);
}
