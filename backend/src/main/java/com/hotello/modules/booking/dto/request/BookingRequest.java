package com.hotello.modules.booking.dto.request;

import com.hotello.common.constant.BookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO request cho việc tạo/cập nhật Booking
 * Chứa thông tin đơn đặt phòng từ client gửi lên
 */
@Getter
@Setter
@Schema(description = "Create or Update Booking Request DTO")
public class BookingRequest {

    /** ID người dùng tạo booking (bắt buộc) */
    @Schema(description = "ID người dùng đặt phòng", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "User ID is required")
    private Integer userId;

    /** ID partner (khách sạn) được đặt (bắt buộc) */
    @Schema(description = "ID khách sạn/partner", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Partner ID is required")
    private Integer partnerId;

    /** ID coupon (tùy chọn, có thể null) */
    @Schema(description = "ID mã giảm giá (nếu có)", example = "3", nullable = true)
    private Integer couponId;

    /** Ngày tạo đơn (nếu null sẽ tự động lấy thời gian hiện tại) */
    @Schema(description = "Ngày đặt (tự động = now nếu null)", example = "2024-11-16T10:30:00", nullable = true)
    private LocalDateTime orderDate;

    /** Tổng tiền (phải > 0) */
    @Schema(description = "Tổng tiền thanh toán", example = "1500000.00", requiredMode = Schema.RequiredMode.REQUIRED)
    @DecimalMin(value = "0.0", inclusive = false, message = "Total amount must be greater than 0")
    private BigDecimal totalAmount;

    /**
     * Trạng thái: Pending, Confirmed, Cancelled, Completed (nếu null sẽ mặc định
     * Pending)
     */
    @Schema(description = "Trạng thái booking", example = "PENDING", nullable = true)
    private BookingStatus status;

    @Schema(description = "Tên khách hàng", example = "Nguyễn Văn A", nullable = true)
    @Size(max = 100, message = "Guest name must not exceed 100 characters")
    private String guestName;

    @Schema(description = "Số điện thoại khách", example = "0901234567", nullable = true)
    @Size(max = 20, message = "Guest phone must not exceed 20 characters")
    private String guestPhone;

    @Schema(description = "Email khách hàng", example = "guest@example.com", nullable = true)
    @Email(message = "Invalid email format")
    @Size(max = 255, message = "Guest email must not exceed 255 characters")
    private String guestEmail;

    /** ID phương thức thanh toán (bắt buộc) */
    @Schema(description = "ID phương thức thanh toán", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Payment method ID is required")
    private Integer paymentMethodId;

    /** Danh sách chi tiết phòng/dịch vụ (bắt buộc, không được rỗng) */
    @Schema(description = "Danh sách phòng/dịch vụ trong đơn", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "Booking items are required")
    private List<BookingItemRequest> items;
}