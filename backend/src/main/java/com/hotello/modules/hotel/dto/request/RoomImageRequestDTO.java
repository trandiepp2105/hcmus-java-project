package com.hotello.modules.hotel.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

/**
 * DTO yêu cầu cho tạo/cập nhật hình ảnh phòng
 * 
 * Các trường bắt buộc:
 * - imageUrl: URL hình ảnh (phải là HTTP/HTTPS URL hợp lệ)
 * - isPrimary: Đánh dấu ảnh chính (true/false)
 * 
 * Các trường tùy chọn:
 * - imageCaption: Chú thích ảnh (tối đa 100 ký tự)
 * - imageType: Loại ảnh (e.g., "BEDROOM", "BATHROOM", "FLOOR_PLAN")
 * 
 * Business Logic:
 * - Nếu isPrimary = true: hệ thống sẽ tắt ảnh chính cũ (nếu có)
 * - Mỗi phòng chỉ được có 1 ảnh chính
 * 
 * Ví dụ request body:
 * {
 *   "imageUrl": "https://example.com/images/room-101-bedroom.jpg",
 *   "isPrimary": true,
 *   "imageCaption": "Master bedroom with sea view",
 *   "imageType": "BEDROOM"
 * }
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomImageRequestDTO {

    /**
     * URL của hình ảnh (bắt buộc)
     * Phải là URL HTTP/HTTPS hợp lệ, ví dụ: https://s3.amazonaws.com/images/room-101.jpg
     * Độ dài tối đa 255 ký tự
     * 
     * Validation:
     * - NotNull: không được null
     * - Pattern: phải bắt đầu bằng http:// hoặc https://
     */
    @NotNull(message = "Image URL must not be null")
    @NotBlank(message = "Image URL must not be blank")
    @Pattern(
        regexp = "^https?://.*", 
        message = "Image URL must be a valid HTTP(S) URL starting with http:// or https://"
    )
    private String imageUrl;

    /**
     * Đánh dấu ảnh chính (bắt buộc)
     * - true: Đây là ảnh đại diện của phòng (hiển thị trong danh sách)
     * - false: Ảnh phụ thêm chi tiết cho phòng
     * 
     * Business Logic:
     * - Khi đặt isPrimary = true: hệ thống sẽ tự động tắt ảnh chính cũ
     * - Mỗi phòng chỉ được có 1 ảnh chính
     * - Nếu muốn thay đổi ảnh chính: gọi API update với isPrimary = true
     * 
     * Ví dụ:
     * - isPrimary = true: Sử dụng làm thumbnail/preview của phòng
     * - isPrimary = false: Ảnh bổ sung (bathroom, balcony, etc.)
     */
    @NotNull(message = "IsPrimary flag must not be null")
    private Boolean isPrimary;

    /**
     * Chú thích/mô tả ảnh (tùy chọn)
     * Ví dụ: "Master bedroom with king-size bed and sea view"
     * Độ dài tối đa 100 ký tự
     * 
     * Có thể null nếu không cần chú thích
     */
    private String imageCaption;

    /**
     * Loại ảnh - phân loại nội dung của ảnh (tùy chọn)
     * Ví dụ: "BEDROOM", "BATHROOM", "BALCONY", "FLOOR_PLAN", "ENTRANCE"
     * 
     * Dùng để:
     * - Tìm kiếm ảnh theo loại (e.g., lấy tất cả ảnh phòng ngủ)
     * - Tổ chức hiển thị ảnh trong UI
     * 
     * Độ dài tối đa 10 ký tự
     * Có thể null nếu không cần phân loại
     */
    private String imageType;
}