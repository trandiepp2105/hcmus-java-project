package com.hotello.androidclient.dto.booking;

import java.util.List;

/**
 * Request DTO for creating a booking
 */
public class BookingRequest {
    private Integer userId;
    private Integer partnerId;
    private Integer couponId;
    private Integer paymentMethodId;
    private String totalAmount;
    private String guestName;
    private String guestPhone;
    private String guestEmail;
    private List<BookingItemRequest> items;

    public BookingRequest() {
    }

    // Getters
    public Integer getUserId() {
        return userId;
    }

    public Integer getPartnerId() {
        return partnerId;
    }

    public Integer getCouponId() {
        return couponId;
    }

    public Integer getPaymentMethodId() {
        return paymentMethodId;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getGuestPhone() {
        return guestPhone;
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public List<BookingItemRequest> getItems() {
        return items;
    }

    // Setters
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public void setPartnerId(Integer partnerId) {
        this.partnerId = partnerId;
    }

    public void setCouponId(Integer couponId) {
        this.couponId = couponId;
    }

    public void setPaymentMethodId(Integer paymentMethodId) {
        this.paymentMethodId = paymentMethodId;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public void setGuestPhone(String guestPhone) {
        this.guestPhone = guestPhone;
    }

    public void setGuestEmail(String guestEmail) {
        this.guestEmail = guestEmail;
    }

    public void setItems(List<BookingItemRequest> items) {
        this.items = items;
    }
}
