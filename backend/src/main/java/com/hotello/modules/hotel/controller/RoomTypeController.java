package com.hotello.modules.hotel.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.hotello.common.dto.response.PageResponse;
import com.hotello.common.dto.response.ResponseData;
import com.hotello.modules.hotel.dto.request.RoomTypeRequestDTO;
import com.hotello.modules.hotel.dto.response.RoomTypeResponseDTO;
import com.hotello.modules.hotel.service.RoomTypeService;

import java.util.List;

/**
 * REST Controller quản lý loại phòng (RoomType)
 * 
 * Cung cấp các endpoint để tạo, đọc, cập nhật, xóa, tìm kiếm loại phòng
 * 
 * Base path: /api/v1/hotels/room-types
 */
@RestController
@RequestMapping("/api/v1/hotels/room-types")
@RequiredArgsConstructor
@Validated
@Slf4j
public class RoomTypeController {

    private final RoomTypeService roomTypeService;

    /**
     * Tạo loại phòng mới
     * 
     * HTTP Method: POST
     * Endpoint: /api/v1/hotels/room-types
     * 
     * Request Body:
     * {
     * "roomTypeName": "VIP Suite",
     * "roomTypePrice": 250.50,
     * "roomTypeCapacity": 2,
     * "roomTypeSize": 45.5,
     * "roomTypeDescription": "Phòng VIP cao cấp với view biển"
     * }
     * 
     * Response (201 Created):
     * {
     * "status": 201,
     * "message": "RoomType added successfully",
     * "data": 5
     * }
     * 
     * Error cases:
     * - 400: Request body không hợp lệ (tên trống, giá âm, dung tích < 1...)
     * - 409: Tên loại phòng đã tồn tại trong DB
     * 
     * @param request DTO chứa thông tin loại phòng (với validation)
     * @return ResponseData chứa ID của loại phòng vừa tạo
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseData<Integer> createRoomType(@Valid @RequestBody RoomTypeRequestDTO request) {
        log.info("Creating new RoomType: partnerId={}, name={}, basePrice={}, price={}",
                request.getPartnerId(), request.getTypeName(),
                request.getBasePrice(), request.getPrice());

        Integer id = roomTypeService.createRoomType(request);

        log.info("RoomType created successfully with ID: {}", id);
        return new ResponseData<>(HttpStatus.CREATED.value(), "RoomType added successfully", id);
    }

    /**
     * Lấy thông tin chi tiết loại phòng theo ID
     * 
     * HTTP Method: GET
     * Endpoint: /api/v1/hotels/room-types/{id}
     * 
     * Path Parameters:
     * - id (Integer, required): ID của loại phòng, >= 1
     * 
     * Response (200 OK):
     * Returns RoomTypeResponseDTO with all room type details
     * 
     * Error cases:
     * - 400: ID không hợp lệ (id < 1)
     * - 404: Loại phòng không tồn tại
     * 
     * @param id ID của loại phòng cần lấy
     * @return ResponseData chứa thông tin loại phòng
     */
    @GetMapping("/{id}")
    public ResponseData<RoomTypeResponseDTO> getRoomTypeDetail(@PathVariable @Min(1) Integer id) {
        log.info("Fetching RoomType details for ID: {}", id);

        RoomTypeResponseDTO roomType = roomTypeService.getRoomTypeById(id);

        log.info("RoomType details retrieved successfully for ID: {}", id);
        return new ResponseData<>(HttpStatus.OK.value(), "RoomType details retrieved", roomType);
    }

    /**
     * Danh sách loại phòng với lọc theo dung tích và phân trang
     * 
     * HTTP Method: GET
     * Endpoint: /api/v1/hotels/room-types
     * 
     * Query Parameters:
     * - capacity (Short, optional): Lọc loại phòng có dung tích = capacity
     * - pageNo (int, optional, default=0): Số trang (bắt đầu từ 0)
     * - pageSize (int, optional, default=10): Số loại phòng trên 1 trang (1-100)
     * 
     * Response (200 OK):
     * Returns PageResponse containing list of RoomTypeResponseDTO
     * 
     * Ví dụ requests:
     * - GET /api/v1/hotels/room-types (tất cả, trang 0, 10 items)
     * - GET /api/v1/hotels/room-types?capacity=2 (loại phòng cho 2 người)
     * - GET /api/v1/hotels/room-types?pageNo=1&pageSize=20 (trang 2, 20
     * items/trang)
     * 
     * Error cases:
     * - 400: pageNo < 0 hoặc pageSize <= 0 hoặc pageSize > 100
     * 
     * @param capacity (optional) Lọc theo dung tích
     * @param pageNo   Số trang (mặc định 0)
     * @param pageSize Số items/trang (mặc định 10, max 100)
     * @return ResponseData chứa PageResponse với danh sách loại phòng
     */
    @GetMapping
    public ResponseData<PageResponse<List<RoomTypeResponseDTO>>> getAllRoomTypes(
            @RequestParam(required = false) Short capacity,
            @RequestParam(defaultValue = "0") @Min(0) int pageNo,
            @RequestParam(defaultValue = "10") @Min(1) int pageSize) {

        log.info("Fetching RoomType list: capacity={}, pageNo={}, pageSize={}", capacity, pageNo, pageSize);

        PageResponse<List<RoomTypeResponseDTO>> roomTypes = roomTypeService.getAllRoomTypes(capacity, pageNo, pageSize);

        log.info("RoomType list retrieved successfully: totalPage={}", roomTypes.getTotalPage());
        return new ResponseData<>(HttpStatus.OK.value(), "RoomType list retrieved", roomTypes);
    }

    /**
     * Cập nhật thông tin loại phòng
     * 
     * HTTP Method: PUT
     * Endpoint: /api/v1/hotels/room-types/{id}
     * 
     * Path Parameters:
     * - id (Integer, required): ID của loại phòng, >= 1
     * 
     * Request Body:
     * {
     * "roomTypeName": "VIP Suite Updated",
     * "roomTypePrice": 280.00,
     * "roomTypeCapacity": 2,
     * "roomTypeSize": 50.0,
     * "roomTypeDescription": "Phòng VIP cập nhật với view đẹp"
     * }
     * 
     * Response (200 OK):
     * {
     * "status": 200,
     * "message": "RoomType updated successfully",
     * "data": null
     * }
     * 
     * Error cases:
     * - 400: ID không hợp lệ (id < 1) hoặc request body không hợp lệ
     * - 404: Loại phòng không tồn tại
     * - 409: Tên loại phòng mới đã tồn tại
     * 
     * Business Logic:
     * - Có thể thay đổi bất kỳ trường nào (tên, giá, dung tích, kích thước, mô tả)
     * - Tên phải duy nhất trong DB
     * - Tất cả các Room hiện tại của loại phòng này sẽ được cập nhật theo
     * 
     * @param id      ID của loại phòng cần cập nhật
     * @param request DTO chứa thông tin cập nhật
     * @return ResponseData với message cập nhật thành công
     */
    @PutMapping("/{id}")
    public ResponseData<Void> updateRoomType(@PathVariable @Min(1) Integer id,
            @Valid @RequestBody RoomTypeRequestDTO request) {
        log.info("Updating RoomType ID: {}, new name={}, price={}",
                id, request.getTypeName(), request.getPrice());

        roomTypeService.updateRoomType(id, request);

        log.info("RoomType ID: {} updated successfully", id);
        return new ResponseData<>(HttpStatus.OK.value(), "RoomType updated successfully");
    }

    /**
     * Xóa loại phòng
     * 
     * HTTP Method: DELETE
     * Endpoint: /api/v1/hotels/room-types/{id}
     * 
     * Path Parameters:
     * - id (Integer, required): ID của loại phòng, >= 1
     * 
     * Response (204 No Content):
     * Không có body, chỉ status code 204
     * 
     * Error cases:
     * - 400: ID không hợp lệ (id < 1)
     * - 404: Loại phòng không tồn tại
     * - 409: Không thể xóa - có Room đang sử dụng loại phòng này (ON DELETE
     * RESTRICT)
     * 
     * Business Logic:
     * - Không thể xóa nếu có Room sử dụng loại phòng này
     * - Phải xóa/cập nhật tất cả Room của loại phòng này trước
     * - Sau khi xóa, loại phòng sẽ bị xóa hoàn toàn khỏi hệ thống
     * 
     * @param id ID của loại phòng cần xóa
     * @return ResponseData với message xóa thành công
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseData<Void> deleteRoomType(@PathVariable @Min(1) Integer id) {
        log.info("Deleting RoomType ID: {}", id);

        roomTypeService.deleteRoomType(id);

        log.info("RoomType ID: {} deleted successfully", id);
        return new ResponseData<>(HttpStatus.NO_CONTENT.value(), "RoomType deleted successfully");
    }
}
