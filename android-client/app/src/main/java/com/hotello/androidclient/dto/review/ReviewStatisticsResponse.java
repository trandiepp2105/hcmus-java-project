package com.hotello.androidclient.dto.review;

import java.util.List;
import java.util.Map;

/**
 * Response DTO for review statistics
 */
public class ReviewStatisticsResponse {
    private Double overallRating;
    private Long totalReviews;
    private Map<String, Double> categoryAverages;
    private List<PopularMention> popularMentions;

    public Double getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(Double overallRating) {
        this.overallRating = overallRating;
    }

    public Long getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(Long totalReviews) {
        this.totalReviews = totalReviews;
    }

    public Map<String, Double> getCategoryAverages() {
        return categoryAverages;
    }

    public void setCategoryAverages(Map<String, Double> categoryAverages) {
        this.categoryAverages = categoryAverages;
    }

    public List<PopularMention> getPopularMentions() {
        return popularMentions;
    }

    public void setPopularMentions(List<PopularMention> popularMentions) {
        this.popularMentions = popularMentions;
    }

    public static class PopularMention {
        private String categoryName;
        private Long mentionCount;

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public Long getMentionCount() {
            return mentionCount;
        }

        public void setMentionCount(Long mentionCount) {
            this.mentionCount = mentionCount;
        }
    }
}
