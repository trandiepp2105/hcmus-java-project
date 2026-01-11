package com.hotello.androidclient.dto.payment;

/**
 * Request DTO for VietQR API
 */
public class VietQRRequest {
    private Long amount;
    private String orderId;
    private String description;

    public VietQRRequest() {
    }

    public VietQRRequest(Long amount, String orderId, String description) {
        this.amount = amount;
        this.orderId = orderId;
        this.description = description;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
