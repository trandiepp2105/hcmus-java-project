package com.hotello.modules.partner.controller;

import com.hotello.modules.partner.dto.request.ReviewRequest;
import com.hotello.modules.partner.dto.response.ReviewResponse;
import com.hotello.modules.partner.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Review", description = "Review API - Quản lý đánh giá khách sạn")
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * Create a new review
     */
    @PostMapping
    @Operation(summary = "Tạo đánh giá mới", description = "Tạo đánh giá cho booking đã hoàn thành")
    public ResponseEntity<ReviewResponse> createReview(
            @RequestHeader("User-Id") Integer userId,
            @Valid @RequestBody ReviewRequest request) {

        log.info("Creating review for booking {} by user {}", request.getBookingId(), userId);
        ReviewResponse response = reviewService.createReview(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get review by ID
     */
    @GetMapping("/{reviewId}")
    @Operation(summary = "Lấy chi tiết đánh giá", description = "Lấy đánh giá theo ID")
    public ResponseEntity<ReviewResponse> getReviewById(@PathVariable Integer reviewId) {
        ReviewResponse response = reviewService.getReviewById(reviewId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all reviews for a partner/hotel
     */
    @GetMapping("/partner/{partnerId}")
    @Operation(summary = "Lấy tất cả đánh giá của khách sạn", description = "Lấy danh sách đánh giá theo partner ID")
    public ResponseEntity<List<ReviewResponse>> getReviewsByPartner(@PathVariable Integer partnerId) {
        List<ReviewResponse> reviews = reviewService.getReviewsByPartnerId(partnerId);
        return ResponseEntity.ok(reviews);
    }

    /**
     * Get all reviews by a user
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Lấy tất cả đánh giá của người dùng", description = "Lấy danh sách đánh giá theo user ID")
    public ResponseEntity<List<ReviewResponse>> getReviewsByUser(@PathVariable Integer userId) {
        List<ReviewResponse> reviews = reviewService.getReviewsByUserId(userId);
        return ResponseEntity.ok(reviews);
    }

    /**
     * Get review for a booking
     */
    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Lấy đánh giá của booking", description = "Kiểm tra booking đã được đánh giá chưa")
    public ResponseEntity<ReviewResponse> getReviewByBooking(@PathVariable Integer bookingId) {
        ReviewResponse response = reviewService.getReviewByBookingId(bookingId);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    /**
     * Check if booking has been reviewed
     */
    @GetMapping("/booking/{bookingId}/exists")
    @Operation(summary = "Kiểm tra đã đánh giá chưa", description = "Kiểm tra booking đã có đánh giá hay chưa")
    public ResponseEntity<Boolean> hasBookingBeenReviewed(@PathVariable Integer bookingId) {
        boolean exists = reviewService.hasBookingBeenReviewed(bookingId);
        return ResponseEntity.ok(exists);
    }

    /**
     * Delete a review
     */
    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Xóa đánh giá", description = "Xóa đánh giá (chỉ chủ sở hữu)")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Integer reviewId,
            @RequestHeader("User-Id") Integer userId) {

        reviewService.deleteReview(reviewId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get average rating for a partner
     */
    @GetMapping("/partner/{partnerId}/average")
    @Operation(summary = "Lấy điểm trung bình", description = "Lấy điểm đánh giá trung bình của khách sạn")
    public ResponseEntity<Double> getAverageRating(@PathVariable Integer partnerId) {
        Double average = reviewService.getAverageRatingByPartnerId(partnerId);
        return ResponseEntity.ok(average);
    }

    /**
     * Get review count for a partner
     */
    @GetMapping("/partner/{partnerId}/count")
    @Operation(summary = "Đếm số đánh giá", description = "Đếm tổng số đánh giá của khách sạn")
    public ResponseEntity<Long> getReviewCount(@PathVariable Integer partnerId) {
        Long count = reviewService.getReviewCountByPartnerId(partnerId);
        return ResponseEntity.ok(count);
    }

    /**
     * Get review statistics for a partner
     * Includes overall rating, category averages, and popular mentions
     */
    @GetMapping("/partner/{partnerId}/statistics")
    @Operation(summary = "Lấy thống kê đánh giá", description = "Lấy thống kê chi tiết: điểm trung bình theo category, số lượng đề cập")
    public ResponseEntity<com.hotello.modules.partner.dto.response.ReviewStatisticsResponse> getReviewStatistics(
            @PathVariable Integer partnerId) {
        com.hotello.modules.partner.dto.response.ReviewStatisticsResponse stats = reviewService
                .getReviewStatistics(partnerId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Get paginated reviews for a partner
     */
    @GetMapping("/partner/{partnerId}/paginated")
    @Operation(summary = "Lấy đánh giá phân trang", description = "Lấy danh sách đánh giá với phân trang (mặc định 30/trang)")
    public ResponseEntity<org.springframework.data.domain.Page<ReviewResponse>> getReviewsByPartnerPaginated(
            @PathVariable Integer partnerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        org.springframework.data.domain.Page<ReviewResponse> reviews = reviewService
                .getReviewsByPartnerIdPaginated(partnerId, page, size);
        return ResponseEntity.ok(reviews);
    }
}
