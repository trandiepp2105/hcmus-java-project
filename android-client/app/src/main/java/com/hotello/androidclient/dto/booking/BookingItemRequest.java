package com.hotello.androidclient.dto.booking;

/**
 * Request DTO for a booking item (room in a booking)
 */
public class BookingItemRequest {
    private Integer roomId;
    private String checkIn; // Format: yyyy-MM-dd
    private String checkOut; // Format: yyyy-MM-dd
    private Integer quantity;
    private String price;
    private String specialRequests;

    public BookingItemRequest() {
    }

    // Getters
    public Integer getRoomId() {
        return roomId;
    }

    public String getCheckIn() {
        return checkIn;
    }

    public String getCheckOut() {
        return checkOut;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getPrice() {
        return price;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    // Setters
    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public void setCheckIn(String checkIn) {
        this.checkIn = checkIn;
    }

    public void setCheckOut(String checkOut) {
        this.checkOut = checkOut;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
}
