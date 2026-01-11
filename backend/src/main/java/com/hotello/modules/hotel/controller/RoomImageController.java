package com.hotello.modules.hotel.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.hotello.common.dto.response.ResponseData;
import com.hotello.modules.hotel.dto.request.RoomImageRequestDTO;
import com.hotello.modules.hotel.dto.response.RoomImageResponseDTO;
import com.hotello.modules.hotel.service.RoomImageService;

import java.util.List;

/**
 * API REST quản lý hình ảnh phòng (RoomImage)
 * 
 * Chức năng chính:
 * - CRUD ảnh: Tạo, xem, cập nhật, xóa hình ảnh phòng
 * - Quản lý ảnh chính: Mỗi phòng có 1 ảnh chính (ảnh đại diện)
 * - Tìm kiếm theo loại: Lọc ảnh theo loại (BEDROOM, BATHROOM, etc.)
 * - Thống kê: Đếm tổng ảnh, ảnh chính, ảnh phụ
 * 
 * Base URL: /api/v1/hotels/rooms/{roomId}/images
 * 
 * Quan hệ dữ liệu:
 * - RoomImage: Hình ảnh cụ thể
 * - Room: Phòng chứa hình ảnh (N:1)
 * 
 * Ghi chú quan trọng:
 * - Khi tạo/cập nhật ảnh với isPrimary=true:
 *   → Hệ thống tự động tắt ảnh chính cũ (nếu có)
 * - Mỗi phòng PHẢI có ít nhất 1 ảnh (business requirement)
 * - Loại ảnh (imageType) dùng để phân loại: BEDROOM, BATHROOM, BALCONY, FLOOR_PLAN, ENTRANCE
 */
@RestController
@RequestMapping("/api/v1/hotels/rooms/{roomId}/images")
@RequiredArgsConstructor
@Validated
@Slf4j
public class RoomImageController {

    private final RoomImageService roomImageService;

    // ===== CREATE OPERATION =====

    /**
     * Tạo/tải lên hình ảnh mới cho phòng
     * 
     * Yêu cầu:
     * - roomId phải tồn tại (phòng đang quản lý)
     * - imageUrl phải là URL HTTP/HTTPS hợp lệ
     * - isPrimary: true/false (đánh dấu ảnh chính)
     * 
     * Khi tạo:
     * - Nếu isPrimary=true: hệ thống tự động tắt ảnh chính cũ (nếu có)
     * - uploadDate = ngày hiện tại
     * - Trả về ID của ảnh vừa tạo
     * 
     * @param roomId ID của phòng (phải > 0)
     * @param request DTO chứa thông tin ảnh
     * @return ResponseData chứa ID ảnh vừa tạo
     * @throws ResourceNotFoundException Nếu phòng không tồn tại
     * @throws InvalidDataException Nếu dữ liệu không hợp lệ
     * 
     * HTTP Status: 201 Created
     * 
     * Ví dụ request:
     * POST /api/v1/hotels/rooms/15/images
     * {
     *   "imageUrl": "https://s3.amazonaws.com/images/room-101-bedroom.jpg",
     *   "isPrimary": true,
     *   "imageCaption": "Master bedroom with sea view",
     *   "imageType": "BEDROOM"
     * }
     * 
     * Ví dụ response:
     * {
     *   "statusCode": 201,
     *   "message": "Image added successfully",
     *   "data": 42
     * }
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseData<Integer> addImage(@PathVariable @Min(1) Integer roomId,
                                         @Valid @RequestBody RoomImageRequestDTO request) {
        log.info("Adding new image to room ID: {} - isPrimary: {}, type: {}", 
                 roomId, request.getIsPrimary(), request.getImageType());
        
        Integer imageId = roomImageService.addImageToRoom(roomId, request);
        
        log.info("Image created successfully with ID: {}", imageId);
        return new ResponseData<>(HttpStatus.CREATED.value(), "Image added successfully", imageId);
    }

    // ===== READ OPERATIONS =====

    /**
     * Lấy danh sách tất cả hình ảnh của phòng
     * 
     * Trả về tất cả hình ảnh (cả chính và phụ) của phòng được yêu cầu.
     * 
     * @param roomId ID của phòng (phải > 0)
     * @return ResponseData chứa List<RoomImageResponseDTO>
     * @throws ResourceNotFoundException Nếu phòng không tồn tại
     * 
     * HTTP Status: 200 OK
     * 
     * Ví dụ request:
     * GET /api/v1/hotels/rooms/15/images
     * 
     * Ví dụ response:
     * {
     *   "statusCode": 200,
     *   "message": "Image list retrieved",
     *   "data": [
     *     {
     *       "imageID": 42,
     *       "imageUrl": "https://s3.amazonaws.com/images/room-101-bedroom.jpg",
     *       "isPrimary": true,
     *       "imageCaption": "Master bedroom with sea view",
     *       "imageType": "BEDROOM",
     *       "uploadDate": "2025-01-15"
     *     },
     *     {
     *       "imageID": 43,
     *       "imageUrl": "https://s3.amazonaws.com/images/room-101-bathroom.jpg",
     *       "isPrimary": false,
     *       "imageCaption": "Luxury bathroom",
     *       "imageType": "BATHROOM",
     *       "uploadDate": "2025-01-15"
     *     }
     *   ]
     * }
     */
    @GetMapping
    public ResponseData<List<RoomImageResponseDTO>> getImages(@PathVariable @Min(1) Integer roomId) {
        log.info("Fetching all images for room ID: {}", roomId);
        
        List<RoomImageResponseDTO> images = roomImageService.getImagesByRoomId(roomId);
        
        log.info("Retrieved {} images for room {}", images.size(), roomId);
        return new ResponseData<>(HttpStatus.OK.value(), "Image list retrieved", images);
    }

    /**
     * Lấy chi tiết một hình ảnh cụ thể
     * 
     * Trả về thông tin đầy đủ của ảnh, bao gồm:
     * - Thông tin ảnh: URL, caption, type
     * - Metadata: ngày tải lên, đánh dấu ảnh chính
     * 
     * @param roomId ID của phòng (phải > 0)
     * @param imageId ID của ảnh (phải > 0)
     * @return ResponseData chứa RoomImageResponseDTO
     * @throws ResourceNotFoundException Nếu phòng hoặc ảnh không tồn tại
     *                                   hoặc ảnh không thuộc phòng đó
     * 
     * HTTP Status: 200 OK
     * 
     * Ví dụ request:
     * GET /api/v1/hotels/rooms/15/images/42
     * 
     * Ví dụ response:
     * {
     *   "statusCode": 200,
     *   "message": "Image details retrieved",
     *   "data": {
     *     "imageID": 42,
     *     "imageUrl": "https://s3.amazonaws.com/images/room-101-bedroom.jpg",
     *     "isPrimary": true,
     *     "imageCaption": "Master bedroom with sea view",
     *     "imageType": "BEDROOM",
     *     "uploadDate": "2025-01-15"
     *   }
     * }
     */
    @GetMapping("/{imageId}")
    public ResponseData<RoomImageResponseDTO> getImageDetail(@PathVariable @Min(1) Integer roomId,
                                                             @PathVariable @Min(1) Integer imageId) {
        log.info("Fetching image ID: {} for room ID: {}", imageId, roomId);
        
        RoomImageResponseDTO image = roomImageService.getImageDetail(roomId, imageId);
        
        return new ResponseData<>(HttpStatus.OK.value(), "Image details retrieved", image);
    }

    // ===== UPDATE OPERATION =====

    /**
     * Cập nhật thông tin ảnh (PUT - full update)
     * 
     * Cập nhật các trường sau:
     * - imageUrl: URL hình ảnh mới
     * - isPrimary: Đánh dấu ảnh chính
     * - imageCaption: Chú thích
     * - imageType: Loại ảnh
     * 
     * Lưu ý:
     * - uploadDate KHÔNG thay đổi (giữ nguyên ngày tải lên ban đầu)
     * - Nếu isPrimary=true: hệ thống tắt ảnh chính cũ
     * - Nếu isPrimary=false và ảnh hiện tại là chính: sẽ cảnh báo (phòng không có ảnh chính)
     * 
     * @param roomId ID của phòng (phải > 0)
     * @param imageId ID của ảnh (phải > 0)
     * @param request DTO chứa thông tin cập nhật
     * @throws ResourceNotFoundException Nếu phòng hoặc ảnh không tồn tại
     * @throws InvalidDataException Nếu dữ liệu không hợp lệ
     * 
     * HTTP Status: 200 OK
     * 
     * Ví dụ request:
     * PUT /api/v1/hotels/rooms/15/images/42
     * {
     *   "imageUrl": "https://s3.amazonaws.com/images/room-101-bedroom-new.jpg",
     *   "isPrimary": false,
     *   "imageCaption": "Updated bedroom photo",
     *   "imageType": "BEDROOM"
     * }
     * 
     * Response:
     * {
     *   "statusCode": 200,
     *   "message": "Image updated successfully"
     * }
     */
    @PutMapping("/{imageId}")
    public ResponseData<Void> updateImage(@PathVariable @Min(1) Integer roomId,
                                          @PathVariable @Min(1) Integer imageId,
                                          @Valid @RequestBody RoomImageRequestDTO request) {
        log.info("Updating image ID: {} for room ID: {} - new isPrimary: {}", 
                 imageId, roomId, request.getIsPrimary());
        
        roomImageService.updateRoomImage(roomId, imageId, request);
        
        log.info("Image ID {} updated successfully", imageId);
        return new ResponseData<>(HttpStatus.OK.value(), "Image updated successfully");
    }

    // ===== DELETE OPERATION =====

    /**
     * Xóa hình ảnh khỏi phòng
     * 
     * Lưu ý:
     * - Xóa ảnh là hard delete (xóa vĩnh viễn)
     * - Nếu xóa ảnh chính: phòng sẽ không có ảnh chính (cảnh báo log)
     * - Phòng PHẢI có ít nhất 1 ảnh (xem xét business rules)
     * 
     * @param roomId ID của phòng (phải > 0)
     * @param imageId ID của ảnh (phải > 0)
     * @throws ResourceNotFoundException Nếu phòng hoặc ảnh không tồn tại
     * 
     * HTTP Status: 204 No Content
     * 
     * Ví dụ request:
     * DELETE /api/v1/hotels/rooms/15/images/42
     * 
     * Response:
     * HTTP 204 No Content
     */
    @DeleteMapping("/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseData<Void> deleteImage(@PathVariable @Min(1) Integer roomId,
                                          @PathVariable @Min(1) Integer imageId) {
        log.info("Deleting image ID: {} from room ID: {}", imageId, roomId);
        
        roomImageService.deleteRoomImage(roomId, imageId);
        
        log.info("Image ID {} deleted successfully", imageId);
        return new ResponseData<>(HttpStatus.NO_CONTENT.value(), "Image deleted successfully");
    }
}