package com.hotello.modules.partner.model;

import com.hotello.modules.booking.model.Booking;
import com.hotello.modules.user.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Review Entity - represents customer reviews for hotel partners
 * Each review is linked to a specific booking
 */
@Entity
@Table(name = "review")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Link to booking (one review per booking)
    @Column(name = "booking_id", nullable = false)
    private Integer bookingId;

    // Partner (hotel) being reviewed
    @Column(name = "partner_id", nullable = false)
    private Integer partnerId;

    // User who wrote the review
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    // Overall rating (1-5 stars)
    @Column(name = "overall_rating", nullable = false)
    private Integer overallRating;

    // Review comment/text
    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    // Privacy option - hide user's full name
    @Column(name = "is_anonymous", nullable = false)
    @Builder.Default
    private Boolean isAnonymous = false;

    // Timestamps
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // One-to-Many: Category ratings
    @OneToMany(mappedBy = "review", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ReviewCategoryRating> categoryRatings = new ArrayList<>();

    // One-to-Many: Media (images/videos)
    @OneToMany(mappedBy = "review", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ReviewMedia> media = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper methods
    public void addCategoryRating(ReviewCategoryRating rating) {
        categoryRatings.add(rating);
        rating.setReview(this);
    }

    public void addMedia(ReviewMedia mediaItem) {
        media.add(mediaItem);
        mediaItem.setReview(this);
    }
}
