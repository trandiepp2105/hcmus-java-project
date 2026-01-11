package com.hotello.modules.partner.service.impl;

import com.hotello.modules.booking.repository.BookingRepository;
import com.hotello.modules.booking.model.Booking;
import com.hotello.common.constant.BookingStatus;
import com.hotello.modules.partner.dto.request.ReviewRequest;
import com.hotello.modules.partner.dto.response.ReviewResponse;
import com.hotello.modules.partner.model.Review;
import com.hotello.modules.partner.model.ReviewCategoryRating;
import com.hotello.modules.partner.model.ReviewMedia;
import com.hotello.modules.partner.repository.ReviewRepository;
import com.hotello.modules.partner.repository.ReviewCategoryRatingRepository;
import com.hotello.modules.partner.repository.ReviewMediaRepository;
import com.hotello.modules.partner.repository.PartnerRepository;
import com.hotello.modules.partner.service.ReviewService;
import com.hotello.modules.partner.util.MediaType;
import com.hotello.modules.user.repository.UserRepository;
import com.hotello.modules.user.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewCategoryRatingRepository categoryRatingRepository;
    private final ReviewMediaRepository mediaRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final PartnerRepository partnerRepository;

    @Override
    @Transactional
    public ReviewResponse createReview(Integer userId, ReviewRequest request) {
        log.info("Creating review for booking {} by user {}", request.getBookingId(), userId);

        // Validate booking exists and belongs to user
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + request.getBookingId()));

        if (!booking.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized: Booking does not belong to user");
        }

        // Check if booking is completed
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new IllegalArgumentException("Cannot review incomplete booking");
        }

        // Check if already reviewed
        if (hasBookingBeenReviewed(request.getBookingId())) {
            throw new IllegalArgumentException("Booking has already been reviewed");
        }

        // Create review
        Review review = Review.builder()
                .bookingId(request.getBookingId())
                .partnerId(request.getPartnerId())
                .userId(userId)
                .overallRating(request.getOverallRating())
                .comment(request.getComment())
                .isAnonymous(request.getIsAnonymous() != null ? request.getIsAnonymous() : false)
                .categoryRatings(new ArrayList<>())
                .media(new ArrayList<>())
                .build();

        // Add category ratings
        if (request.getCategoryRatings() != null) {
            for (ReviewRequest.CategoryRatingRequest catReq : request.getCategoryRatings()) {
                ReviewCategoryRating catRating = ReviewCategoryRating.builder()
                        .review(review)
                        .category(catReq.getCategory())
                        .rating(catReq.getRating())
                        .build();
                review.addCategoryRating(catRating);
            }
        }

        // Add media
        if (request.getMediaList() != null && !request.getMediaList().isEmpty()) {
            int order = 0;
            for (ReviewRequest.MediaRequest mediaReq : request.getMediaList()) {
                ReviewMedia media = ReviewMedia.builder()
                        .review(review)
                        .mediaUrl(mediaReq.getMediaUrl())
                        .mediaType(MediaType.valueOf(mediaReq.getMediaType()))
                        .displayOrder(order++)
                        .build();
                review.addMedia(media);
            }
        }

        Review savedReview = reviewRepository.save(review);
        log.info("Review created with ID: {}", savedReview.getId());

        return mapToResponse(savedReview);
    }

    @Override
    public ReviewResponse getReviewById(Integer reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found: " + reviewId));
        return mapToResponse(review);
    }

    @Override
    public List<ReviewResponse> getReviewsByPartnerId(Integer partnerId) {
        List<Review> reviews = reviewRepository.findByPartnerIdOrderByCreatedAtDesc(partnerId);
        return reviews.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReviewResponse> getReviewsByUserId(Integer userId) {
        List<Review> reviews = reviewRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return reviews.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ReviewResponse getReviewByBookingId(Integer bookingId) {
        return reviewRepository.findByBookingId(bookingId)
                .map(this::mapToResponse)
                .orElse(null);
    }

    @Override
    public boolean hasBookingBeenReviewed(Integer bookingId) {
        return reviewRepository.existsByBookingId(bookingId);
    }

    @Override
    @Transactional
    public void deleteReview(Integer reviewId, Integer userId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found: " + reviewId));

        // Only allow deletion by review owner
        if (!review.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized: Cannot delete review");
        }

        reviewRepository.delete(review);
        log.info("Review {} deleted by user {}", reviewId, userId);
    }

    @Override
    public Double getAverageRatingByPartnerId(Integer partnerId) {
        Double average = reviewRepository.getAverageRatingByPartnerId(partnerId);
        return average != null ? average : 0.0;
    }

    @Override
    public Long getReviewCountByPartnerId(Integer partnerId) {
        return reviewRepository.countByPartnerId(partnerId);
    }

    /**
     * Map Review entity to ReviewResponse DTO
     */
    private ReviewResponse mapToResponse(Review review) {
        // Get user info
        User user = userRepository.findById(review.getUserId()).orElse(null);
        String userName = "Anonymous";
        String userAvatar = null;

        if (user != null) {
            if (review.getIsAnonymous()) {
                // Show only first name + last initial
                String name = user.getName();
                if (name != null && name.contains(" ")) {
                    String[] parts = name.split(" ");
                    userName = parts[0] + " " + parts[parts.length - 1].charAt(0) + ".";
                } else {
                    userName = name != null ? name.charAt(0) + "***" : "Anonymous";
                }
            } else {
                userName = user.getName();
                userAvatar = user.getAvatarUrl();
            }
        }

        // Get partner name
        String partnerName = partnerRepository.findById(review.getPartnerId())
                .map(p -> p.getPartnerName())
                .orElse(null);

        // Room type name - would need BookingItem relationship to retrieve
        // For now, set to null (can be retrieved separately if needed)
        String roomTypeName = null;

        // Map category ratings
        List<ReviewResponse.CategoryRatingResponse> categoryResponses = review.getCategoryRatings().stream()
                .map(cat -> ReviewResponse.CategoryRatingResponse.builder()
                        .category(cat.getCategory())
                        .categoryNameVi(cat.getCategory().getNameVi())
                        .rating(cat.getRating())
                        .build())
                .collect(Collectors.toList());

        // Map media
        List<ReviewResponse.MediaResponse> mediaResponses = review.getMedia().stream()
                .map(media -> ReviewResponse.MediaResponse.builder()
                        .id(media.getId())
                        .mediaUrl(media.getMediaUrl())
                        .mediaType(media.getMediaType().name())
                        .build())
                .collect(Collectors.toList());

        return ReviewResponse.builder()
                .id(review.getId())
                .bookingId(review.getBookingId())
                .partnerId(review.getPartnerId())
                .partnerName(partnerName)
                .userId(review.getUserId())
                .userName(userName)
                .userAvatar(userAvatar)
                .roomTypeName(roomTypeName)
                .overallRating(review.getOverallRating())
                .comment(review.getComment())
                .isAnonymous(review.getIsAnonymous())
                .createdAt(review.getCreatedAt())
                .categoryRatings(categoryResponses)
                .media(mediaResponses)
                .build();
    }

    @Override
    public com.hotello.modules.partner.dto.response.ReviewStatisticsResponse getReviewStatistics(Integer partnerId) {
        log.info("Getting review statistics for partner: {}", partnerId);

        // Get overall rating and count
        Double overallRating = getAverageRatingByPartnerId(partnerId);
        Long totalReviews = getReviewCountByPartnerId(partnerId);

        // Keep 1-5 scale
        Double displayRating = overallRating != null ? overallRating : 0.0;

        // Get category averages
        List<Object[]> categoryData = categoryRatingRepository.findCategoryAveragesByPartnerId(partnerId);
        java.util.Map<String, Double> categoryAverages = new java.util.LinkedHashMap<>();
        List<com.hotello.modules.partner.dto.response.ReviewStatisticsResponse.PopularMention> popularMentions = new ArrayList<>();

        for (Object[] row : categoryData) {
            com.hotello.modules.partner.util.ReviewCategory category = (com.hotello.modules.partner.util.ReviewCategory) row[0];
            Double avgRating = (Double) row[1];
            Long count = (Long) row[2];

            // Keep 1-5 scale
            Double displayAvg = avgRating != null ? avgRating : 0.0;
            categoryAverages.put(category.getNameVi(), Math.round(displayAvg * 10.0) / 10.0);

            popularMentions
                    .add(com.hotello.modules.partner.dto.response.ReviewStatisticsResponse.PopularMention.builder()
                            .categoryName(category.getNameVi())
                            .mentionCount(count)
                            .build());
        }

        return com.hotello.modules.partner.dto.response.ReviewStatisticsResponse.builder()
                .overallRating(Math.round(displayRating * 10.0) / 10.0)
                .totalReviews(totalReviews)
                .categoryAverages(categoryAverages)
                .popularMentions(popularMentions)
                .build();
    }

    @Override
    public org.springframework.data.domain.Page<ReviewResponse> getReviewsByPartnerIdPaginated(
            Integer partnerId, int page, int size) {
        log.info("Getting paginated reviews for partner: {}, page: {}, size: {}", partnerId, page, size);

        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                page, size, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC,
                        "createdAt"));

        org.springframework.data.domain.Page<Review> reviewPage = reviewRepository.findByPartnerId(partnerId, pageable);

        return reviewPage.map(this::mapToResponse);
    }
}
