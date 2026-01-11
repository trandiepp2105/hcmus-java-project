package com.hotello.modules.booking.dto.response;

import com.hotello.common.constant.BookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO response cho Booking
 * Trả về thông tin đầy đủ của booking cho client
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin chi tiết của một booking")
public class BookingResponse {
    /** ID booking (Primary Key) */
    @Schema(description = "ID duy nhất của booking", example = "101")
    private Integer bookingId;

    /** Mã đặt chỗ (cho việc hiển thị/tra cứu) */
    @Schema(description = "Mã đặt chỗ (10 số)", example = "1316434927")
    private String bookingCode;

    /** ID người dùng tạo booking */
    @Schema(description = "ID người dùng", example = "1")
    private Integer userId;

    /** ID partner (khách sạn) */
    @Schema(description = "ID khách sạn", example = "5")
    private Integer partnerId;

    /** ID coupon (có thể null) */
    @Schema(description = "ID coupon (nếu có)", example = "3", nullable = true)
    private Integer couponId;

    /** Ngày tạo đơn */
    @Schema(description = "Ngày giờ đặt phòng", example = "2024-11-16T10:30:00")
    private LocalDateTime orderDate;

    /** Tổng tiền */
    @Schema(description = "Tổng số tiền", example = "1500000.00")
    private BigDecimal totalAmount;

    /** Trạng thái: Pending, Confirmed, Cancelled, Completed */
    @Schema(description = "Trạng thái hiện tại", example = "CONFIRMED")
    private BookingStatus status;

    /** Tên khách hàng */
    @Schema(description = "Tên khách hàng", example = "Nguyễn Văn A", nullable = true)
    private String guestName;

    /** Số điện thoại khách */
    @Schema(description = "Số điện thoại khách", example = "0901234567", nullable = true)
    private String guestPhone;

    /** Email khách */
    @Schema(description = "Email khách hàng", example = "guest@example.com", nullable = true)
    private String guestEmail;

    /** Tên khách sạn */
    @Schema(description = "Tên khách sạn", example = "Melia Ba Vi")
    private String partnerName;

    /** Địa chỉ khách sạn */
    @Schema(description = "Địa chỉ khách sạn", example = "Ba Vi, Hanoi")
    private String partnerAddress;

    /** Ảnh đại diện khách sạn */
    @Schema(description = "URL ảnh khách sạn", example = "https://example.com/image.jpg")
    private String partnerImage;

    /** Trạng thái đã đánh giá */
    @Schema(description = "Đã đánh giá chưa", example = "false")
    private Boolean isReviewed;

    /** Danh sách chi tiết phòng/dịch vụ trong booking */
    @Schema(description = "Danh sách phòng trong đơn")
    private List<BookingItemResponse> items;
}
