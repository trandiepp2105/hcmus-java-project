package com.hotello.modules.hotel.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import com.hotello.modules.hotel.util.RoomStatus;

/**
 * DTO yêu cầu cho tạo/cập nhật phòng
 * 
 * Các trường bắt buộc:
 * - roomNumber: Số phòng (không rỗng, độ dài tối đa 10 ký tự)
 * - partnerId: ID khách sạn (> 0)
 * - roomTypeId: ID loại phòng (> 0)
 * 
 * Các trường tùy chọn:
 * - roomDescription: Mô tả phòng (tối đa 500 ký tự)
 * - status: Trạng thái (mặc định: AVAILABLE)
 * 
 * Ví dụ request body:
 * {
 * "roomNumber": "101",
 * "partnerId": 1,
 * "roomTypeId": 5,
 * "roomDescription": "Deluxe room",
 * "status": "AVAILABLE"
 * }
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomRequestDTO {

    /**
     * Số phòng của phòng
     * Ví dụ: "101", "202", "A101", "501-VIP"
     * Bắt buộc, độ dài tối đa 10 ký tự
     */
    @NotBlank(message = "Room number must not be blank")
    private String roomNumber;

    /**
     * ID của khách sạn (Partner) chủ sở hữu phòng
     * Bắt buộc, phải lớn hơn 0
     * Phòng phải thuộc về một khách sạn cụ thể
     */
    @NotNull(message = "Partner ID must not be null")
    @Min(value = 1, message = "Partner ID must be greater than 0")
    private Integer partnerId;

    /**
     * ID của loại phòng (RoomType) mà phòng này thuộc về
     * Bắt buộc, phải lớn hơn 0
     * Loại phòng xác định giá, sức chứa, diện tích, mô tả mặc định
     */
    @NotNull(message = "Room type ID must not be null")
    @Min(value = 1, message = "Room type ID must be greater than 0")
    private Integer roomTypeId;

    /**
     * Mô tả chi tiết về phòng (tùy chọn)
     * Ví dụ: "Spacious double room with balcony and sea view"
     * Độ dài tối đa 500 ký tự
     * Có thể null nếu sử dụng mô tả mặc định từ RoomType
     */
    private String roomDescription;

    /**
     * Trạng thái phòng (tùy chọn, mặc định: AVAILABLE khi tạo mới)
     * Giá trị hợp lệ: AVAILABLE, BOOKED, MAINTENANCE, UNAVAILABLE
     * 
     * - AVAILABLE: Phòng sẵn sàng cho khách đặt
     * - BOOKED: Phòng đã được đặt
     * - MAINTENANCE: Phòng đang bảo trì
     * - UNAVAILABLE: Phòng tạm thời không khả dụng (khác với MAINTENANCE)
     * 
     * Có thể null khi tạo mới (mặc định AVAILABLE)
     */
    private RoomStatus status;
}