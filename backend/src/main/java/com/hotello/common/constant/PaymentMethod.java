package com.hotello.common.constant;

/**
 * Enum định nghĩa các phương thức thanh toán
 * Sử dụng để đảm bảo tính nhất quán và type-safe
 */
public enum PaymentMethod {
    CREDIT_CARD("Credit Card"),
    DEBIT_CARD("Debit Card"),
    CASH("Cash"),
    BANK_TRANSFER("Bank Transfer"),
    E_WALLET("E-Wallet"),
    MOMO("MoMo"),
    ZALO_PAY("ZaloPay"),
    VNPAY("VNPay"),
    PAYPAL("PayPal");

    private final String value;

    PaymentMethod(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Chuyển đổi từ String sang PaymentMethod enum
     * 
     * @param value Giá trị string cần chuyển đổi
     * @return PaymentMethod enum tương ứng
     * @throws IllegalArgumentException nếu value không hợp lệ
     */
    public static PaymentMethod fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (PaymentMethod method : PaymentMethod.values()) {
            if (method.value.equalsIgnoreCase(value)) {
                return method;
            }
        }
        throw new IllegalArgumentException(
                "Invalid payment method: " + value + ". Valid values are: " + getAllValues());
    }

    /**
     * Lấy danh sách tất cả các giá trị hợp lệ
     * 
     * @return String chứa tất cả các giá trị
     */
    public static String getAllValues() {
        StringBuilder sb = new StringBuilder();
        for (PaymentMethod method : PaymentMethod.values()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(method.getValue());
        }
        return sb.toString();
    }

    /**
     * Kiểm tra xem phương thức thanh toán có cần xử lý online không
     * 
     * @return true nếu cần xử lý online (Credit Card, E-Wallet, các cổng thanh
     *         toán...)
     */
    public boolean isOnlinePayment() {
        return this == CREDIT_CARD || this == DEBIT_CARD || this == E_WALLET ||
                this == MOMO || this == ZALO_PAY || this == VNPAY || this == PAYPAL;
    }

    /**
     * Kiểm tra xem có phải là ví điện tử Việt Nam không
     * 
     * @return true nếu là ví điện tử VN (MoMo, ZaloPay, VNPay)
     */
    public boolean isVietnameseEWallet() {
        return this == MOMO || this == ZALO_PAY || this == VNPAY;
    }

    @Override
    public String toString() {
        return value;
    }
}
