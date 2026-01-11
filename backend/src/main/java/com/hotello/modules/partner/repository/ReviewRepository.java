package com.hotello.modules.partner.repository;

import com.hotello.modules.partner.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Review entity
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    /**
     * Find all reviews by partner ID, ordered by creation date (newest first)
     */
    List<Review> findByPartnerIdOrderByCreatedAtDesc(Integer partnerId);

    /**
     * Find paginated reviews by partner ID
     */
    Page<Review> findByPartnerId(Integer partnerId, Pageable pageable);

    /**
     * Find all reviews by user ID, ordered by creation date (newest first)
     */
    List<Review> findByUserIdOrderByCreatedAtDesc(Integer userId);

    /**
     * Find review by booking ID
     */
    Optional<Review> findByBookingId(Integer bookingId);

    /**
     * Check if booking has been reviewed
     */
    boolean existsByBookingId(Integer bookingId);

    /**
     * Count reviews by partner ID
     */
    long countByPartnerId(Integer partnerId);

    /**
     * Get average rating for a partner
     */
    @Query("SELECT AVG(r.overallRating) FROM Review r WHERE r.partnerId = :partnerId")
    Double getAverageRatingByPartnerId(@Param("partnerId") Integer partnerId);
}
