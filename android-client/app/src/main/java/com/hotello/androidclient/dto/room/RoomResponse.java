package com.hotello.androidclient.dto.room;

import java.math.BigDecimal;

/**
 * Room response DTO matching backend RoomResponseDTO
 */
public class RoomResponse {
    // Room basic info
    private Integer roomId;
    private String roomNumber;
    private Short roomFloor;
    private String roomViewType;
    private String roomDescription;
    private String status; // AVAILABLE, BOOKED, MAINTENANCE, UNAVAILABLE

    // Partner (Hotel) info
    private Integer partnerId;
    private String partnerName;

    // RoomType info
    private Integer roomTypeId;
    private String roomTypeName;
    private BigDecimal roomTypePrice;
    private Short roomTypeCapacity;
    private BigDecimal roomTypeSize;
    private String roomTypeDescription;

    // Timestamps
    private String createdDate;
    private String lastUpdated;

    // Constructors
    public RoomResponse() {
    }

    // Getters
    public Integer getRoomId() {
        return roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public Short getRoomFloor() {
        return roomFloor;
    }

    public String getRoomViewType() {
        return roomViewType;
    }

    public String getRoomDescription() {
        return roomDescription;
    }

    public String getStatus() {
        return status;
    }

    public Integer getPartnerId() {
        return partnerId;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public Integer getRoomTypeId() {
        return roomTypeId;
    }

    public String getRoomTypeName() {
        return roomTypeName;
    }

    public BigDecimal getRoomTypePrice() {
        return roomTypePrice;
    }

    public Short getRoomTypeCapacity() {
        return roomTypeCapacity;
    }

    public BigDecimal getRoomTypeSize() {
        return roomTypeSize;
    }

    public String getRoomTypeDescription() {
        return roomTypeDescription;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    // Setters
    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public void setRoomFloor(Short roomFloor) {
        this.roomFloor = roomFloor;
    }

    public void setRoomViewType(String roomViewType) {
        this.roomViewType = roomViewType;
    }

    public void setRoomDescription(String roomDescription) {
        this.roomDescription = roomDescription;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPartnerId(Integer partnerId) {
        this.partnerId = partnerId;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

    public void setRoomTypeId(Integer roomTypeId) {
        this.roomTypeId = roomTypeId;
    }

    public void setRoomTypeName(String roomTypeName) {
        this.roomTypeName = roomTypeName;
    }

    public void setRoomTypePrice(BigDecimal roomTypePrice) {
        this.roomTypePrice = roomTypePrice;
    }

    public void setRoomTypeCapacity(Short roomTypeCapacity) {
        this.roomTypeCapacity = roomTypeCapacity;
    }

    public void setRoomTypeSize(BigDecimal roomTypeSize) {
        this.roomTypeSize = roomTypeSize;
    }

    public void setRoomTypeDescription(String roomTypeDescription) {
        this.roomTypeDescription = roomTypeDescription;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    /**
     * Get formatted price string
     */
    public String getFormattedPrice() {
        if (roomTypePrice != null) {
            return String.format("%,.0f VND", roomTypePrice);
        }
        return "N/A";
    }

    /**
     * Check if room is available
     */
    public boolean isAvailable() {
        return "AVAILABLE".equalsIgnoreCase(status);
    }
}
