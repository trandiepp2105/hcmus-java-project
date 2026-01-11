package com.hotello.modules.partner.repository;

import com.hotello.modules.partner.model.ReviewCategoryRating;
import com.hotello.modules.partner.util.ReviewCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewCategoryRatingRepository extends JpaRepository<ReviewCategoryRating, Integer> {

    List<ReviewCategoryRating> findByReview_Id(Integer reviewId);

    Optional<ReviewCategoryRating> findByReview_IdAndCategory(Integer reviewId, ReviewCategory category);

    /**
     * Get average rating for each category for a partner's reviews
     * Returns Object[] where [0] = ReviewCategory, [1] = Average rating (Double),
     * [2] = Count
     */
    @Query("SELECT r.category, AVG(r.rating), COUNT(r.category) FROM ReviewCategoryRating r " +
            "WHERE r.review.partnerId = :partnerId GROUP BY r.category ORDER BY COUNT(r.category) DESC")
    List<Object[]> findCategoryAveragesByPartnerId(@Param("partnerId") Integer partnerId);
}
