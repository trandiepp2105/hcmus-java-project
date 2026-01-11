package com.hotello.common.constant;

/**
 * Enum định nghĩa các trạng thái thanh toán
 * Sử dụng để đảm bảo tính nhất quán và type-safe
 */
public enum PaymentStatus {
    PENDING("Pending"),
    PROCESSING("Processing"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    REFUNDED("Refunded"),
    PARTIALLY_REFUNDED("Partially Refunded"),
    CANCELLED("Cancelled"),
    EXPIRED("Expired");

    private final String value;

    PaymentStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Chuyển đổi từ String sang PaymentStatus enum
     * 
     * @param value Giá trị string cần chuyển đổi
     * @return PaymentStatus enum tương ứng
     * @throws IllegalArgumentException nếu value không hợp lệ
     */
    public static PaymentStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (PaymentStatus status : PaymentStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException(
                "Invalid payment status: " + value + ". Valid values are: " + getAllValues());
    }

    /**
     * Lấy danh sách tất cả các giá trị hợp lệ
     * 
     * @return String chứa tất cả các giá trị
     */
    public static String getAllValues() {
        StringBuilder sb = new StringBuilder();
        for (PaymentStatus status : PaymentStatus.values()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(status.getValue());
        }
        return sb.toString();
    }

    /**
     * Kiểm tra xem trạng thái có phải là trạng thái cuối cùng không
     * 
     * @return true nếu là trạng thái cuối (Completed, Failed, Refunded, Cancelled)
     */
    public boolean isFinalState() {
        return this == COMPLETED || this == FAILED || this == REFUNDED ||
                this == PARTIALLY_REFUNDED || this == CANCELLED || this == EXPIRED;
    }

    /**
     * Kiểm tra xem có thể refund không
     * 
     * @return true nếu có thể refund (Completed)
     */
    public boolean canRefund() {
        return this == COMPLETED;
    }

    /**
     * Kiểm tra xem có thể cancel không
     * 
     * @return true nếu có thể cancel (Pending hoặc Processing)
     */
    public boolean canCancel() {
        return this == PENDING || this == PROCESSING;
    }

    @Override
    public String toString() {
        return value;
    }
}
