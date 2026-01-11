package com.hotello.androidclient.dto.booking;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BookingItemResponse {
    private Integer orderItemId;
    private Integer roomId;
    private String checkIn;
    private String checkOut;
    private Integer quantity;
    private String price; // Keep as String to avoid parsing issues initially, or BigDecimal if Gson
                          // handles it well. String is safer for display.
    // Backend sends Decimal, but let's check BookingResponse status - it uses
    // String. Let's assume String for consistency w/ existing codebase for now or
    // Double.
    // Existing BookingResponse uses String for totalAmount. So let's use
    // String/Double.
    // Check BookingResponse: private String totalAmount; -> String.
    private String specialRequests;

    public Integer getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Integer orderItemId) {
        this.orderItemId = orderItemId;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public String getCheckIn() {
        return checkIn; // Backend sends LocalDate "yyyy-MM-dd"
    }

    public void setCheckIn(String checkIn) {
        this.checkIn = checkIn;
    }

    public String getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(String checkOut) {
        this.checkOut = checkOut;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }

    private String roomTypeName;

    public String getRoomTypeName() {
        return roomTypeName;
    }

    public void setRoomTypeName(String roomTypeName) {
        this.roomTypeName = roomTypeName;
    }
}
