package com.hotello.androidclient.dto.review;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ReviewResponse {
    @SerializedName("id")
    private Integer id;

    @SerializedName("reviewId")
    private Integer reviewId;

    @SerializedName("bookingId")
    private Integer bookingId;

    @SerializedName("partnerId")
    private Integer partnerId;

    @SerializedName("partnerName")
    private String partnerName;

    @SerializedName("userId")
    private Integer userId;

    @SerializedName("userName")
    private String userName;

    @SerializedName("userAvatar")
    private String userAvatar;

    @SerializedName("roomTypeName")
    private String roomTypeName;

    @SerializedName("overallRating")
    private Integer overallRating;

    @SerializedName("rating")
    private Double rating;

    @SerializedName("comment")
    private String comment;

    @SerializedName("isAnonymous")
    private Boolean isAnonymous;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("categoryRatings")
    private List<CategoryRatingResponse> categoryRatings;

    @SerializedName("media")
    private List<MediaResponse> media;

    // Constructors
    public ReviewResponse() {
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getReviewId() {
        return reviewId != null ? reviewId : id;
    }

    public void setReviewId(Integer reviewId) {
        this.reviewId = reviewId;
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

    public String getPartnerName() {
        return partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }

    public String getRoomTypeName() {
        return roomTypeName;
    }

    public void setRoomTypeName(String roomTypeName) {
        this.roomTypeName = roomTypeName;
    }

    public Integer getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(Integer overallRating) {
        this.overallRating = overallRating;
    }

    /**
     * Get rating - returns overallRating if rating is null
     */
    public Double getRating() {
        if (rating != null) {
            return rating;
        }
        return overallRating != null ? overallRating.doubleValue() : null;
    }

    public void setRating(Double rating) {
        this.rating = rating;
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

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public List<CategoryRatingResponse> getCategoryRatings() {
        return categoryRatings;
    }

    public void setCategoryRatings(List<CategoryRatingResponse> categoryRatings) {
        this.categoryRatings = categoryRatings;
    }

    public List<MediaResponse> getMedia() {
        return media;
    }

    public void setMedia(List<MediaResponse> media) {
        this.media = media;
    }

    // Inner class for category rating
    public static class CategoryRatingResponse {
        @SerializedName("category")
        private String category;

        @SerializedName("categoryNameVi")
        private String categoryNameVi;

        @SerializedName("rating")
        private Integer rating;

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getCategoryNameVi() {
            return categoryNameVi;
        }

        public void setCategoryNameVi(String categoryNameVi) {
            this.categoryNameVi = categoryNameVi;
        }

        public Integer getRating() {
            return rating;
        }

        public void setRating(Integer rating) {
            this.rating = rating;
        }
    }

    // Inner class for media
    public static class MediaResponse {
        @SerializedName("id")
        private Integer id;

        @SerializedName("mediaUrl")
        private String mediaUrl;

        @SerializedName("mediaType")
        private String mediaType;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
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
