package com.hotello.androidclient.dto.booking;

import java.util.List;

/**
 * Response DTO for booking data from server
 */
public class BookingResponse {
    private Integer bookingId;
    private String bookingCode;
    private Integer userId;
    private Integer partnerId;
    private Integer couponId;
    private String orderDate;
    private String totalAmount;
    private String status;
    private String guestName;
    private String guestPhone;
    private String guestEmail;
    private String partnerName;
    private String partnerAddress;
    private String partnerImage;
    private Boolean isReviewed;
    private List<BookingItemResponse> items;

    public void setIsReviewed(Boolean isReviewed) {
        this.isReviewed = isReviewed;
    }

    public Boolean getIsReviewed() {
        return isReviewed;
    }

    public BookingResponse() {
    }

    // Getters
    public Integer getBookingId() {
        return bookingId;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public Integer getUserId() {
        return userId;
    }

    public Integer getPartnerId() {
        return partnerId;
    }

    public Integer getCouponId() {
        return couponId;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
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

    // Setters
    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public void setBookingCode(String bookingCode) {
        this.bookingCode = bookingCode;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public void setPartnerId(Integer partnerId) {
        this.partnerId = partnerId;
    }

    public void setCouponId(Integer couponId) {
        this.couponId = couponId;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getPartnerName() {
        return partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

    public String getPartnerAddress() {
        return partnerAddress;
    }

    public void setPartnerAddress(String partnerAddress) {
        this.partnerAddress = partnerAddress;
    }

    public String getPartnerImage() {
        return partnerImage;
    }

    public void setPartnerImage(String partnerImage) {
        this.partnerImage = partnerImage;
    }

    public List<BookingItemResponse> getItems() {
        return items;
    }

    public void setItems(List<BookingItemResponse> items) {
        this.items = items;
    }
}
