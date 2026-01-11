package com.hotello.androidclient.dto.booking;

import com.google.gson.annotations.SerializedName;

/**
 * Special requests model matching backend DTO
 * All fields are optional
 */
public class SpecialRequests {

    @SerializedName("nonSmoking")
    private Boolean nonSmoking;

    @SerializedName("connectingRooms")
    private Boolean connectingRooms;

    @SerializedName("highFloor")
    private Boolean highFloor;

    @SerializedName("otherRequests")
    private String otherRequests;

    @SerializedName("checkInTime")
    private String checkInTime;

    @SerializedName("checkOutTime")
    private String checkOutTime;

    public SpecialRequests() {
    }

    // Getters and Setters
    public Boolean getNonSmoking() {
        return nonSmoking;
    }

    public void setNonSmoking(Boolean nonSmoking) {
        this.nonSmoking = nonSmoking;
    }

    public Boolean getConnectingRooms() {
        return connectingRooms;
    }

    public void setConnectingRooms(Boolean connectingRooms) {
        this.connectingRooms = connectingRooms;
    }

    public Boolean getHighFloor() {
        return highFloor;
    }

    public void setHighFloor(Boolean highFloor) {
        this.highFloor = highFloor;
    }

    public String getOtherRequests() {
        return otherRequests;
    }

    public void setOtherRequests(String otherRequests) {
        this.otherRequests = otherRequests;
    }

    public String getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(String checkInTime) {
        this.checkInTime = checkInTime;
    }

    public String getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(String checkOutTime) {
        this.checkOutTime = checkOutTime;
    }
}
