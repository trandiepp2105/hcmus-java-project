package com.hotello.modules.partner.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Response DTO for review statistics
 * Contains overall rating, total count, and category averages
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewStatisticsResponse {

    /**
     * Overall average rating (1-10 scale for display, converted from 1-5)
     */
    private Double overallRating;

    /**
     * Total number of reviews
     */
    private Long totalReviews;

    /**
     * Average rating for each category
     * Key: Category name in Vietnamese (e.g., "Vệ sinh", "Tiện nghi phòng")
     * Value: Average rating (1-10 scale)
     */
    private Map<String, Double> categoryAverages;

    /**
     * Most mentioned categories (sorted by mention count)
     */
    private List<PopularMention> popularMentions;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PopularMention {
        private String categoryName;
        private Long mentionCount;
    }
}
