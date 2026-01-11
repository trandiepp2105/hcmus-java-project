package com.hotello.androidclient.dto.booking;

public class PriceCalculationRequest {
    private Integer roomTypeId;
    private Boolean hasInsurance;
    private Boolean hasRefund;

    // Optional context info (not used for base price lookup anymore)
    private String roomName;
    private String checkInDate;
    private String checkOutDate;
    private Integer nights;

    public PriceCalculationRequest(Integer roomTypeId, Boolean hasInsurance, Boolean hasRefund) {
        this.roomTypeId = roomTypeId;
        this.hasInsurance = hasInsurance;
        this.hasRefund = hasRefund;
    }

    public Integer getNights() {
        return nights;
    }

    public void setNights(Integer nights) {
        this.nights = nights;
    }

    public Integer getRoomTypeId() {
        return roomTypeId;
    }

    public void setRoomTypeId(Integer roomTypeId) {
        this.roomTypeId = roomTypeId;
    }

    public Boolean getHasInsurance() {
        return hasInsurance;
    }

    public void setHasInsurance(Boolean hasInsurance) {
        this.hasInsurance = hasInsurance;
    }

    public Boolean getHasRefund() {
        return hasRefund;
    }

    public void setHasRefund(Boolean hasRefund) {
        this.hasRefund = hasRefund;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(String checkInDate) {
        this.checkInDate = checkInDate;
    }

    public String getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(String checkOutDate) {
        this.checkOutDate = checkOutDate;
    }
}
