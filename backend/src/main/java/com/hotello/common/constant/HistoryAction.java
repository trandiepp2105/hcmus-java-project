package com.hotello.common.constant;

/**
 * Enum định nghĩa các loại hành động (action) trong lịch sử booking
 * Sử dụng để tracking các thay đổi trên booking
 */
public enum HistoryAction {
    CREATED("Created"),
    UPDATED("Updated"),
    CONFIRMED("Confirmed"),
    CANCELLED("Cancelled"),
    COMPLETED("Completed"),
    CHECKED_IN("Checked In"),
    CHECKED_OUT("Checked Out"),
    PAYMENT_RECEIVED("Payment Received"),
    REFUND_PROCESSED("Refund Processed"),
    MODIFIED("Modified"),
    NO_SHOW("No Show");

    private final String value;

    HistoryAction(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Chuyển đổi từ String sang HistoryAction enum
     * 
     * @param value Giá trị string cần chuyển đổi
     * @return HistoryAction enum tương ứng
     * @throws IllegalArgumentException nếu value không hợp lệ
     */
    public static HistoryAction fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (HistoryAction action : HistoryAction.values()) {
            if (action.value.equalsIgnoreCase(value)) {
                return action;
            }
        }
        throw new IllegalArgumentException(
                "Invalid history action: " + value + ". Valid values are: " + getAllValues());
    }

    /**
     * Lấy danh sách tất cả các giá trị hợp lệ
     * 
     * @return String chứa tất cả các giá trị
     */
    public static String getAllValues() {
        StringBuilder sb = new StringBuilder();
        for (HistoryAction action : HistoryAction.values()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(action.getValue());
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return value;
    }
}
