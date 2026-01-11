package com.hotello.modules.hotel.dto.response;

import lombok.*;
import java.time.LocalDate;

/**
 * DTO trả về thông tin chi tiết hình ảnh phòng
 * 
 * Chứa đầy đủ thông tin về một ảnh phòng bao gồm:
 * - Thông tin ảnh: imageID, imageUrl, isPrimary, caption, type
 * - Metadata: uploadDate (ngày tải lên)
 * 
 * Ví dụ response:
 * {
 *   "imageID": 42,
 *   "imageUrl": "https://s3.amazonaws.com/images/room-101-bedroom.jpg",
 *   "isPrimary": true,
 *   "imageCaption": "Master bedroom with sea view",
 *   "imageType": "BEDROOM",
 *   "uploadDate": "2025-01-15"
 * }
 * 
 * Dùng cho:
 * - GET /api/v1/hotels/rooms/{roomId}/images: trả về List<RoomImageResponseDTO>
 * - GET /api/v1/hotels/rooms/{roomId}/images/{imageId}: trả về RoomImageResponseDTO
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomImageResponseDTO {
    
    /**
     * ID duy nhất của hình ảnh (Primary Key)
     */
    private Integer id;
    
    /**
     * URL của hình ảnh (HTTP/HTTPS)
     * Ví dụ: https://s3.amazonaws.com/images/room-101-bedroom.jpg
     * Độ dài tối đa 255 ký tự
     */
    private String imageUrl;
    
    /**
     * Đánh dấu ảnh chính (true = ảnh đại diện, false = ảnh phụ)
     * 
     * Ý nghĩa:
     * - true: Đây là ảnh được chọn làm thumbnail/preview của phòng
     *   → Hiển thị trong danh sách phòng, tìm kiếm, booking
     * - false: Ảnh bổ sung chi tiết khác
     *   → Hiển thị khi xem chi tiết phòng
     * 
     * Constraint: Mỗi phòng chỉ được có 1 ảnh chính (isPrimary = true)
     */
    private Boolean isPrimary;
    
    /**
     * Chú thích/mô tả ảnh
     * Ví dụ: "Master bedroom with king-size bed and sea view"
     * Độ dài tối đa 100 ký tự
     * 
     * Dùng để cung cấp thêm thông tin về ảnh, giúp người dùng hiểu nội dung ảnh
     * Có thể hiển thị khi di chuột qua ảnh
     */
    private String imageCaption;
    
    /**
     * Loại ảnh - phân loại nội dung của ảnh
     * Ví dụ: "BEDROOM", "BATHROOM", "BALCONY", "FLOOR_PLAN", "ENTRANCE"
     * Độ dài tối đa 10 ký tự
     * 
     * Dùng để:
     * - Tìm kiếm ảnh theo loại
     * - Tổ chức hiển thị ảnh trong UI (group by imageType)
     * - Filter ảnh khi xem chi tiết phòng
     */
    private String imageType;
    
    /**
     * Ngày tải lên hình ảnh
     * Format: LocalDate (YYYY-MM-DD)
     * 
     * Tự động được thiết lập = ngày hiện tại khi ảnh được tạo
     * Không thay đổi khi update ảnh (chỉ cập nhật metadata, không re-upload)
     */
    private LocalDate uploadDate;
}