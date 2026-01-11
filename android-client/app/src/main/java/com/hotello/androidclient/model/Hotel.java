package com.hotello.androidclient.model;

import java.util.List;

public class Hotel {
    private Integer partnerId; // Added for API integration
    private String name;
    private String location;
    private String propertyType;
    private float rating;
    private int reviewsCount;
    private int starRating;
    private String mainImageUrl;
    private List<String> thumbnailImageUrls;
    private boolean hasBreakfast;
    private boolean noPrePayment;
    private String dealText;
    private int xuPoints;
    private String originalPrice;
    private String currentPrice;
    private String priceDetails;
    private int roomsAvailable;
    private List<String> amenities;

    // Constructor
    public Hotel(String name, String location, String propertyType, float rating,
            int reviewsCount, int starRating, String mainImageUrl,
            List<String> thumbnailImageUrls, boolean hasBreakfast,
            boolean noPrePayment, String dealText, int xuPoints,
            String originalPrice, String currentPrice, String priceDetails,
            int roomsAvailable, List<String> amenities) {
        this.name = name;
        this.location = location;
        this.propertyType = propertyType;
        this.rating = rating;
        this.reviewsCount = reviewsCount;
        this.starRating = starRating;
        this.mainImageUrl = mainImageUrl;
        this.thumbnailImageUrls = thumbnailImageUrls;
        this.hasBreakfast = hasBreakfast;
        this.noPrePayment = noPrePayment;
        this.dealText = dealText;
        this.xuPoints = xuPoints;
        this.originalPrice = originalPrice;
        this.currentPrice = currentPrice;
        this.priceDetails = priceDetails;
        this.roomsAvailable = roomsAvailable;
        this.amenities = amenities;
    }

    // Getters
    public Integer getPartnerId() {
        return partnerId;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getPropertyType() {
        return propertyType;
    }

    public float getRating() {
        return rating;
    }

    public int getReviewsCount() {
        return reviewsCount;
    }

    public int getStarRating() {
        return starRating;
    }

    public String getMainImageUrl() {
        return mainImageUrl;
    }

    public List<String> getThumbnailImageUrls() {
        return thumbnailImageUrls;
    }

    public boolean hasBreakfast() {
        return hasBreakfast;
    }

    public boolean hasNoPrePayment() {
        return noPrePayment;
    }

    public String getDealText() {
        return dealText;
    }

    public int getXuPoints() {
        return xuPoints;
    }

    public String getOriginalPrice() {
        return originalPrice;
    }

    public String getCurrentPrice() {
        return currentPrice;
    }

    public String getPriceDetails() {
        return priceDetails;
    }

    public int getRoomsAvailable() {
        return roomsAvailable;
    }

    public List<String> getAmenities() {
        return amenities;
    }

    // Setters
    public void setPartnerId(Integer partnerId) {
        this.partnerId = partnerId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setPropertyType(String propertyType) {
        this.propertyType = propertyType;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public void setReviewsCount(int reviewsCount) {
        this.reviewsCount = reviewsCount;
    }

    public void setStarRating(int starRating) {
        this.starRating = starRating;
    }

    public void setMainImageUrl(String mainImageUrl) {
        this.mainImageUrl = mainImageUrl;
    }

    public void setThumbnailImageUrls(List<String> thumbnailImageUrls) {
        this.thumbnailImageUrls = thumbnailImageUrls;
    }

    public void setHasBreakfast(boolean hasBreakfast) {
        this.hasBreakfast = hasBreakfast;
    }

    public void setNoPrePayment(boolean noPrePayment) {
        this.noPrePayment = noPrePayment;
    }

    public void setDealText(String dealText) {
        this.dealText = dealText;
    }

    public void setXuPoints(int xuPoints) {
        this.xuPoints = xuPoints;
    }

    public void setOriginalPrice(String originalPrice) {
        this.originalPrice = originalPrice;
    }

    public void setCurrentPrice(String currentPrice) {
        this.currentPrice = currentPrice;
    }

    public void setPriceDetails(String priceDetails) {
        this.priceDetails = priceDetails;
    }

    public void setRoomsAvailable(int roomsAvailable) {
        this.roomsAvailable = roomsAvailable;
    }

    public void setAmenities(List<String> amenities) {
        this.amenities = amenities;
    }
}
