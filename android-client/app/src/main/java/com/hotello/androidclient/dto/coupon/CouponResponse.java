package com.hotello.androidclient.dto.coupon;

import com.google.gson.annotations.SerializedName;

public class CouponResponse {
    @SerializedName("couponId")
    private Integer couponId;

    @SerializedName("code")
    private String code;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("discountType")
    private String discountType; // "PERCENTAGE" or "FIXED"

    @SerializedName("discountValue")
    private Double discountValue;

    @SerializedName("minOrderAmount")
    private Double minOrderAmount;

    @SerializedName("maxDiscountAmount")
    private Double maxDiscountAmount;

    @SerializedName("validFrom")
    private String validFrom;

    @SerializedName("validTo")
    private String validTo;

    @SerializedName("usageLimit")
    private Integer usageLimit;

    @SerializedName("partnerId")
    private Integer partnerId;

    // Constructors
    public CouponResponse() {
    }

    // Getters and Setters
    public Integer getCouponId() {
        return couponId;
    }

    public void setCouponId(Integer couponId) {
        this.couponId = couponId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public Double getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(Double discountValue) {
        this.discountValue = discountValue;
    }

    public Double getMinOrderAmount() {
        return minOrderAmount;
    }

    public void setMinOrderAmount(Double minOrderAmount) {
        this.minOrderAmount = minOrderAmount;
    }

    public Double getMaxDiscountAmount() {
        return maxDiscountAmount;
    }

    public void setMaxDiscountAmount(Double maxDiscountAmount) {
        this.maxDiscountAmount = maxDiscountAmount;
    }

    public String getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(String validFrom) {
        this.validFrom = validFrom;
    }

    public String getValidTo() {
        return validTo;
    }

    public void setValidTo(String validTo) {
        this.validTo = validTo;
    }

    public Integer getUsageLimit() {
        return usageLimit;
    }

    public void setUsageLimit(Integer usageLimit) {
        this.usageLimit = usageLimit;
    }

    public Integer getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(Integer partnerId) {
        this.partnerId = partnerId;
    }
}
