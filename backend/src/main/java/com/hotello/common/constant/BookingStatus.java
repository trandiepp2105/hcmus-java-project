package com.hotello.common.constant;

/**
 * Enum định nghĩa các trạng thái của Booking theo luồng nghiệp vụ
 * 
 * Luồng trạng thái:
 * 1. UNPAID -> Đặt phòng thành công, thanh toán tại khách sạn
 * 2. PAID -> Đặt phòng thành công, đã thanh toán online
 * 3. CHECKED_IN -> Khách đã check-in và thanh toán (nếu là UNPAID)
 * 4. COMPLETED -> Khách đã check-out
 * 5. CANCELLED -> Đã hủy
 */
public enum BookingStatus {
    UNPAID("Unpaid", "Chưa thanh toán"),
    PAID("Paid", "Đã thanh toán"),
    CHECKED_IN("Checked In", "Đã nhận phòng"),
    CANCELLED("Cancelled", "Đã hủy"),
    COMPLETED("Completed", "Hoàn thành");

    private final String value;
    private final String valueVi;

    BookingStatus(String value, String valueVi) {
        this.value = value;
        this.valueVi = valueVi;
    }

    public String getValue() {
        return value;
    }

    public String getValueVi() {
        return valueVi;
    }

    /**
     * Chuyển đổi từ String sang BookingStatus enum
     * 
     * @param value Giá trị string cần chuyển đổi
     * @return BookingStatus enum tương ứng
     * @throws IllegalArgumentException nếu value không hợp lệ
     */
    public static BookingStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (BookingStatus status : BookingStatus.values()) {
            if (status.value.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException(
                "Invalid booking status: " + value + ". Valid values are: " + getAllValues());
    }

    /**
     * Lấy danh sách tất cả các giá trị hợp lệ
     * 
     * @return String chứa tất cả các giá trị
     */
    public static String getAllValues() {
        StringBuilder sb = new StringBuilder();
        for (BookingStatus status : BookingStatus.values()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(status.getValue());
        }
        return sb.toString();
    }

    /**
     * Kiểm tra xem trạng thái có thể hủy không
     * Chỉ có thể hủy khi chưa check-in (UNPAID hoặc PAID)
     * 
     * @return true nếu có thể hủy
     */
    public boolean canCancel() {
        return this == UNPAID || this == PAID;
    }

    /**
     * Kiểm tra xem trạng thái có thể check-in không
     * Có thể check-in khi đã đặt phòng (UNPAID hoặc PAID)
     * 
     * @return true nếu có thể check-in
     */
    public boolean canCheckIn() {
        return this == UNPAID || this == PAID;
    }

    /**
     * Kiểm tra xem trạng thái có thể check-out không
     * Chỉ có thể check-out khi đã check-in
     * 
     * @return true nếu có thể check-out
     */
    public boolean canCheckOut() {
        return this == CHECKED_IN;
    }

    /**
     * Kiểm tra xem có thể hoàn tiền không
     * Chỉ booking đã hủy mới có thể hoàn tiền
     * 
     * @return true nếu có thể hoàn tiền
     */
    public boolean canRefund() {
        return this == CANCELLED;
    }

    /**
     * Kiểm tra xem có thể đánh giá không
     * Chỉ booking đã hoàn thành mới được đánh giá
     * 
     * @return true nếu có thể đánh giá
     */
    public boolean canReview() {
        return this == COMPLETED;
    }

    /**
     * Kiểm tra xem có cần thanh toán không
     * 
     * @return true nếu chưa thanh toán
     */
    public boolean needsPayment() {
        return this == UNPAID;
    }

    @Override
    public String toString() {
        return value;
    }
}
