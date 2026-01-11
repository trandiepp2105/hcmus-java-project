package com.hotello.androidclient.data.model;

public class RecentlyViewedHotel {
    private int partnerId;
    private String name;
    private String primaryImageUrl;
    private double basePrice;
    private double price;
    private double rating;
    private int reviewCount;
    private String address;

    public RecentlyViewedHotel() {
    }

    public RecentlyViewedHotel(int partnerId, String name, String primaryImageUrl, double basePrice, double price,
            double rating, int reviewCount, String address) {
        this.partnerId = partnerId;
        this.name = name;
        this.primaryImageUrl = primaryImageUrl;
        this.basePrice = basePrice;
        this.price = price;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.address = address;
    }

    public int getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(int partnerId) {
        this.partnerId = partnerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPrimaryImageUrl() {
        return primaryImageUrl;
    }

    public void setPrimaryImageUrl(String primaryImageUrl) {
        this.primaryImageUrl = primaryImageUrl;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
