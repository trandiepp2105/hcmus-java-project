package com.hotello.androidclient.dto.partner;

import com.google.gson.annotations.SerializedName;

/**
 * Partner (Hotel) response DTO matching backend PartnerResponse
 */
public class PartnerResponse {
    private Integer partnerId;
    private String partnerName;
    private String description;
    private String contactEmail;
    private String contactPhone;
    private String status;
    private String createdAt;

    // Image
    private String primaryImageUrl;

    // Address Fields (flat fields from backend)
    private String fullAddress;
    private String province;
    private String district;
    private String ward;

    // Address Fields (legacy)
    private AddressResponse address;

    // Room Pricing & Availability
    private Double basePrice;
    private Double discountedPrice;
    private Double totalPriceWithTax;
    private Integer roomsNeeded;
    private Integer availableRooms;
    @SerializedName("roomTypeName")
    private String roomTypeName;

    @SerializedName("rating")
    private Double rating;

    @SerializedName("reviewCount")
    private Long reviewCount;

    // Constructors
    public PartnerResponse() {
    }

    // Getters
    public Integer getPartnerId() {
        return partnerId;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public String getDescription() {
        return description;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getPrimaryImageUrl() {
        return primaryImageUrl;
    }

    public AddressResponse getAddress() {
        return address;
    }

    public Double getBasePrice() {
        return basePrice;
    }

    public Double getDiscountedPrice() {
        return discountedPrice;
    }

    public Double getTotalPriceWithTax() {
        return totalPriceWithTax;
    }

    public Integer getRoomsNeeded() {
        return roomsNeeded;
    }

    public Integer getAvailableRooms() {
        return availableRooms;
    }

    public String getRoomTypeName() {
        return roomTypeName;
    }

    public Double getRating() {
        return rating;
    }

    public Long getReviewCount() {
        return reviewCount;
    }

    // Setters
    public void setPartnerId(Integer partnerId) {
        this.partnerId = partnerId;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setPrimaryImageUrl(String primaryImageUrl) {
        this.primaryImageUrl = primaryImageUrl;
    }

    public void setAddress(AddressResponse address) {
        this.address = address;
    }

    public void setBasePrice(Double basePrice) {
        this.basePrice = basePrice;
    }

    public void setDiscountedPrice(Double discountedPrice) {
        this.discountedPrice = discountedPrice;
    }

    public void setTotalPriceWithTax(Double totalPriceWithTax) {
        this.totalPriceWithTax = totalPriceWithTax;
    }

    public void setRoomsNeeded(Integer roomsNeeded) {
        this.roomsNeeded = roomsNeeded;
    }

    public void setAvailableRooms(Integer availableRooms) {
        this.availableRooms = availableRooms;
    }

    public void setRoomTypeName(String roomTypeName) {
        this.roomTypeName = roomTypeName;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public void setReviewCount(Long reviewCount) {
        this.reviewCount = reviewCount;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getWard() {
        return ward;
    }

    public void setWard(String ward) {
        this.ward = ward;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }

    /**
     * Get location string - builds from ward, district, province
     */
    public String getLocation() {
        // Try flat fields first (from backend)
        if (ward != null || district != null || province != null) {
            StringBuilder location = new StringBuilder();
            if (ward != null && !ward.isEmpty()) {
                location.append(ward);
            }
            if (district != null && !district.isEmpty()) {
                if (location.length() > 0)
                    location.append(", ");
                location.append(district);
            }
            if (province != null && !province.isEmpty()) {
                if (location.length() > 0)
                    location.append(", ");
                location.append(province);
            }
            return location.toString();
        }

        // Fallback to legacy address object
        if (address != null) {
            return address.getFullAddress();
        }
        return "";
    }

    /**
     * Get full address string
     */
    public String getFullAddress() {
        // Return flat field if available
        if (fullAddress != null && !fullAddress.isEmpty()) {
            return fullAddress;
        }

        // Build from ward, district, province
        if (ward != null || district != null || province != null) {
            return getLocation();
        }

        // Fallback to legacy address object
        if (address != null) {
            return address.getFullAddress();
        }
        return "";
    }
}
