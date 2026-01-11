package com.hotello.androidclient.dto.roomtype;

import java.math.BigDecimal;

/**
 * RoomType response DTO matching backend RoomTypeResponseDTO
 */
public class RoomTypeResponse {
    private Integer id;
    private Integer partnerId;
    private String partnerName;
    private String typeName;
    private String description;
    private Integer baseCapacity;
    private Integer maxCapacity;
    private BigDecimal basePrice;
    private BigDecimal price;
    private Long availableRoomCount;
    private Long totalRoomCount;
    private String imageUrl;
    private Double totalPriceWithTax;

    public RoomTypeResponse() {
    }

    // Getters
    public Double getTotalPriceWithTax() {
        return totalPriceWithTax;
    }

    public void setTotalPriceWithTax(Double totalPriceWithTax) {
        this.totalPriceWithTax = totalPriceWithTax;
    }

    // Getters
    public Integer getId() {
        return id;
    }

    public Integer getPartnerId() {
        return partnerId;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public String getTypeName() {
        return typeName;
    }

    public String getDescription() {
        return description;
    }

    public Integer getBaseCapacity() {
        return baseCapacity;
    }

    public Integer getMaxCapacity() {
        return maxCapacity;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Long getAvailableRoomCount() {
        return availableRoomCount;
    }

    public Long getTotalRoomCount() {
        return totalRoomCount;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    // Setters
    public void setId(Integer id) {
        this.id = id;
    }

    public void setPartnerId(Integer partnerId) {
        this.partnerId = partnerId;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setBaseCapacity(Integer baseCapacity) {
        this.baseCapacity = baseCapacity;
    }

    public void setMaxCapacity(Integer maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setAvailableRoomCount(Long availableRoomCount) {
        this.availableRoomCount = availableRoomCount;
    }

    public void setTotalRoomCount(Long totalRoomCount) {
        this.totalRoomCount = totalRoomCount;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * Check if this room type has available rooms
     */
    public boolean isAvailable() {
        return availableRoomCount != null && availableRoomCount > 0;
    }

    /**
     * Get formatted price string
     */
    public String getFormattedPrice() {
        if (price != null) {
            return String.format("%,.0f", price);
        }
        return "N/A";
    }
}
