package com.hotello.modules.partner.model;

import com.hotello.modules.partner.util.ReviewCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ReviewCategoryRating Entity - stores rating for a specific category
 * Each review can have multiple category ratings (location, service, etc.)
 */
@Entity
@Table(name = "review_category_rating")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewCategoryRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Many-to-One: Parent review
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id", nullable = false)
    private Review review;

    // Category being rated (enum)
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private ReviewCategory category;

    // Rating for this category (1-5 stars)
    @Column(name = "rating", nullable = false)
    private Integer rating;
}
