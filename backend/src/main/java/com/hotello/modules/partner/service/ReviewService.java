package com.hotello.modules.partner.service;

import com.hotello.modules.partner.dto.request.ReviewRequest;
import com.hotello.modules.partner.dto.response.ReviewResponse;

import java.util.List;

/**
 * Service interface for Review operations
 */
public interface ReviewService {

    /**
     * Create a new review
     * 
     * @param userId  ID of the user creating the review
     * @param request Review data
     * @return Created review
     */
    ReviewResponse createReview(Integer userId, ReviewRequest request);

    /**
     * Get a review by ID
     * 
     * @param reviewId Review ID
     * @return Review details
     */
    ReviewResponse getReviewById(Integer reviewId);

    /**
     * Get all reviews for a specific partner/hotel
     * 
     * @param partnerId Partner/Hotel ID
     * @return List of reviews
     */
    List<ReviewResponse> getReviewsByPartnerId(Integer partnerId);

    /**
     * Get all reviews by a specific user
     * 
     * @param userId User ID
     * @return List of reviews by the user
     */
    List<ReviewResponse> getReviewsByUserId(Integer userId);

    /**
     * Get review for a specific booking
     * 
     * @param bookingId Booking ID
     * @return Review for the booking (or null if not reviewed)
     */
    ReviewResponse getReviewByBookingId(Integer bookingId);

    /**
     * Check if a booking has been reviewed
     * 
     * @param bookingId Booking ID
     * @return true if already reviewed
     */
    boolean hasBookingBeenReviewed(Integer bookingId);

    /**
     * Delete a review
     * 
     * @param reviewId Review ID
     * @param userId   User ID (for authorization)
     */
    void deleteReview(Integer reviewId, Integer userId);

    /**
     * Get average rating for a partner
     * 
     * @param partnerId Partner ID
     * @return Average rating (1.0 - 5.0)
     */
    Double getAverageRatingByPartnerId(Integer partnerId);

    /**
     * Get review count for a partner
     * 
     * @param partnerId Partner ID
     * @return Number of reviews
     */
    Long getReviewCountByPartnerId(Integer partnerId);

    /**
     * Get review statistics for a partner
     * Includes overall rating, category averages, and popular mentions
     * 
     * @param partnerId Partner ID
     * @return Review statistics
     */
    com.hotello.modules.partner.dto.response.ReviewStatisticsResponse getReviewStatistics(Integer partnerId);

    /**
     * Get paginated reviews for a partner
     * 
     * @param partnerId Partner ID
     * @param page      Page number (0-indexed)
     * @param size      Page size
     * @return Page of reviews
     */
    org.springframework.data.domain.Page<ReviewResponse> getReviewsByPartnerIdPaginated(
            Integer partnerId, int page, int size);
}
