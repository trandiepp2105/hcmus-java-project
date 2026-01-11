package com.hotello.androidclient.dto.review;

import java.util.List;

public class ReviewRequest {
    private Integer bookingId;
    private Integer partnerId;
    private Integer overallRating;
    private String comment;
    private Boolean isAnonymous;
    private List<CategoryRatingRequest> categoryRatings;
    private List<MediaRequest> mediaList;

    public ReviewRequest() {
    }

    public ReviewRequest(Integer bookingId, Integer partnerId, Integer overallRating, String comment,
            Boolean isAnonymous, List<CategoryRatingRequest> categoryRatings, List<MediaRequest> mediaList) {
        this.bookingId = bookingId;
        this.partnerId = partnerId;
        this.overallRating = overallRating;
        this.comment = comment;
        this.isAnonymous = isAnonymous;
        this.categoryRatings = categoryRatings;
        this.mediaList = mediaList;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(Integer partnerId) {
        this.partnerId = partnerId;
    }

    public Integer getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(Integer overallRating) {
        this.overallRating = overallRating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Boolean getIsAnonymous() {
        return isAnonymous;
    }

    public void setIsAnonymous(Boolean isAnonymous) {
        this.isAnonymous = isAnonymous;
    }

    public List<CategoryRatingRequest> getCategoryRatings() {
        return categoryRatings;
    }

    public void setCategoryRatings(List<CategoryRatingRequest> categoryRatings) {
        this.categoryRatings = categoryRatings;
    }

    public List<MediaRequest> getMediaList() {
        return mediaList;
    }

    public void setMediaList(List<MediaRequest> mediaList) {
        this.mediaList = mediaList;
    }

    public static class CategoryRatingRequest {
        private String category; // Send as String nicely or Enum if Gson handles it
        private Integer rating;

        public CategoryRatingRequest() {
        }

        public CategoryRatingRequest(String category, Integer rating) {
            this.category = category;
            this.rating = rating;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public Integer getRating() {
            return rating;
        }

        public void setRating(Integer rating) {
            this.rating = rating;
        }
    }

    public static class MediaRequest {
        private String mediaUrl;
        private String mediaType;

        public MediaRequest() {
        }

        public MediaRequest(String mediaUrl, String mediaType) {
            this.mediaUrl = mediaUrl;
            this.mediaType = mediaType;
        }

        public String getMediaUrl() {
            return mediaUrl;
        }

        public void setMediaUrl(String mediaUrl) {
            this.mediaUrl = mediaUrl;
        }

        public String getMediaType() {
            return mediaType;
        }

        public void setMediaType(String mediaType) {
            this.mediaType = mediaType;
        }
    }
}
