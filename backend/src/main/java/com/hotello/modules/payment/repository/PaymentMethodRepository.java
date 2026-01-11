package com.hotello.modules.payment.repository;

import com.hotello.modules.payment.model.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for PaymentMethod entity
 * Provides CRUD operations and custom queries
 */
@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Integer> {

    /**
     * Find payment method by provider code
     */
    Optional<PaymentMethod> findByProvider(String provider);

    /**
     * Find all active payment methods
     */
    List<PaymentMethod> findByIsActiveTrue();

    /**
     * Check if provider exists
     */
    boolean existsByProvider(String provider);
}
