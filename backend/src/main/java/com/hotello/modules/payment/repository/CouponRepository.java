package com.hotello.modules.payment.repository;

import com.hotello.modules.payment.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Coupon entity
 * Provides CRUD operations and custom queries for coupon management
 */
@Repository
public interface CouponRepository extends JpaRepository<Coupon, Integer> {

    /**
     * Find coupon by code (unique)
     */
    Optional<Coupon> findByCode(String code);

    /**
     * Find all active coupons
     */
    List<Coupon> findByIsActiveTrue();

    /**
     * Find coupons that are currently valid (active and within date range)
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND c.startDate <= :currentDate AND c.endDate >= :currentDate")
    List<Coupon> findValidCoupons(@Param("currentDate") LocalDate currentDate);

    /**
     * Find coupons by end date after a specific date
     */
    List<Coupon> findByEndDateAfter(LocalDate date);

    /**
     * Check if coupon code exists
     */
    boolean existsByCode(String code);
}
