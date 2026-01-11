package com.hotello.androidclient.dto.booking;

public class PriceCalculationResponse {
    private Long totalPrice;
    private Long basePrice;
    private Long taxAndFees;
    private Long insurancePrice;
    private Long refundPrice;
    private Long discount;

    public Long getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Long totalPrice) {
        this.totalPrice = totalPrice;
    }

    public Long getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(Long basePrice) {
        this.basePrice = basePrice;
    }

    public Long getTaxAndFees() {
        return taxAndFees;
    }

    public void setTaxAndFees(Long taxAndFees) {
        this.taxAndFees = taxAndFees;
    }

    public Long getInsurancePrice() {
        return insurancePrice;
    }

    public void setInsurancePrice(Long insurancePrice) {
        this.insurancePrice = insurancePrice;
    }

    public Long getRefundPrice() {
        return refundPrice;
    }

    public void setRefundPrice(Long refundPrice) {
        this.refundPrice = refundPrice;
    }

    public Long getDiscount() {
        return discount;
    }

    public void setDiscount(Long discount) {
        this.discount = discount;
    }
}
