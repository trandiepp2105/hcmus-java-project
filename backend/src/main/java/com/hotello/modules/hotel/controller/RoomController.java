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
import com.hotello.modules.hotel.dto.request.RoomRequestDTO;
import com.hotello.modules.hotel.dto.response.RoomResponseDTO;
import com.hotello.modules.hotel.service.RoomService;
import com.hotello.modules.hotel.util.RoomStatus;

import java.util.List;

/**
 * API REST quản lý Phòng (Room) trong Hotel/Partner
 * 
 * Chức năng chính:
 * - CRUD phòng: Tạo, xem, cập nhật, xóa
 * - Tìm kiếm/Lọc: Theo tầng, số phòng, trạng thái
 * - Quản lý trạng thái: Cập nhật status phòng (AVAILABLE, BOOKED, MAINTENANCE,
 * UNAVAILABLE)
 * 
 * Base URL: /api/v1/hotels/rooms
 * 
 * Quan hệ dữ liệu:
 * - Room: Phòng cụ thể (1 phòng = 1 Partner + 1 RoomType)
 * - Partner: Khách sạn chủ sở hữu phòng (N:1)
 * - RoomType: Loại phòng định nghĩa thuộc tính (N:1)
 */
@RestController
@RequestMapping("/api/v1/hotels/rooms")
@RequiredArgsConstructor
@Validated
@Slf4j
public class RoomController {

    private final RoomService roomService;

    // ===== CREATE OPERATION =====

    /**
     * Tạo phòng mới
     * 
     * Yêu cầu:
     * - Số phòng phải unique trong hệ thống (hoặc unique per partner - tùy
     * business)
     * - Partner ID phải tồn tại (khách sạn)
     * - RoomType ID phải tồn tại (loại phòng)
     * - Tầng >= 0
     * 
     * Khi tạo:
     * - Status mặc định: AVAILABLE
     * - Thời gian tạo: LocalDate.now()
     * 
     * @param request DTO chứa thông tin phòng mới
     * @return ResponseData chứa ID phòng vừa tạo
     * @throws InvalidDataException      Nếu partnerId null hoặc <= 0
     * @throws ResourceNotFoundException Nếu RoomType không tồn tại
     * 
     *                                   HTTP Status: 201 Created
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseData<Integer> createRoom(@Valid @RequestBody RoomRequestDTO request) {
        log.info("Creating new room: number={}, partner={}, type={}, floor={}",
                request.getRoomNumber(), request.getPartnerId(),
                request.getRoomTypeId());

        Integer roomId = roomService.createRoom(request);

        log.info("Room created successfully with ID: {}", roomId);
        return new ResponseData<>(HttpStatus.CREATED.value(), "Room added successfully", roomId);
    }

    // ===== READ OPERATIONS =====

    /**
     * Lấy thông tin chi tiết của một phòng
     * 
     * Trả về toàn bộ thông tin:
     * - Room properties: roomId, roomNumber, roomFloor, roomViewType, etc.
     * - Partner info: partnerId, partnerName (khách sạn chủ sở hữu)
     * - RoomType info: roomTypeId, roomTypeName, price, capacity, size, description
     * - Timestamps: createdDate, lastUpdated
     * 
     * @param id ID phòng (phải > 0)
     * @return ResponseData chứa RoomResponseDTO đầy đủ
     * @throws ResourceNotFoundException Nếu phòng không tồn tại
     * 
     *                                   HTTP Status: 200 OK
     */
    @GetMapping("/{id}")
    public ResponseData<RoomResponseDTO> getRoomDetail(@PathVariable @Min(1) Integer id) {
        log.info("Getting room detail with ID: {}", id);
        RoomResponseDTO room = roomService.getRoomById(id);
        return new ResponseData<>(HttpStatus.OK.value(), "Room details retrieved", room);
    }

    /**
     * Lấy danh sách phòng với tìm kiếm, lọc, và phân trang
     * 
     * Hỗ trợ lọc:
     * - floor: Tầng cụ thể (0 = tầng trệt, 1 = lầu 1, ...)
     * - number: Số phòng (tìm kiếm substring)
     * 
     * Hỗ trợ phân trang:
     * - pageNo: Số trang bắt đầu từ 0 (mặc định 0)
     * - pageSize: Số mục trên trang, mặc định 10, tối đa 100
     * 
     * @param floor    Tầng (optional, null = không lọc theo tầng)
     * @param number   Số phòng (optional, substring search)
     * @param pageNo   Số trang (mặc định 0, phải >= 0)
     * @param pageSize Số mục per trang (mặc định 10, max 100)
     * @return ResponseData chứa PageResponse<List<RoomResponseDTO>>
     * @throws InvalidDataException Nếu pageNo < 0 hoặc pageSize <= 0
     * 
     *                              HTTP Status: 200 OK
     */
    @GetMapping
    public ResponseData<PageResponse<List<RoomResponseDTO>>> getAllRooms(
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) String number,
            @RequestParam(defaultValue = "0") @Min(0) int pageNo,
            @RequestParam(defaultValue = "10") @Min(1) int pageSize) {

        log.info("Listing rooms with filters - floor: {}, number: {}, page: {}/{}",
                floor, number, pageNo, pageSize);

        PageResponse<List<RoomResponseDTO>> rooms = roomService.getAllRooms(floor, number, pageNo, pageSize);

        log.info("Retrieved {} rooms from page {}", rooms.getItems().size(), pageNo);
        return new ResponseData<>(HttpStatus.OK.value(), "Room list retrieved", rooms);
    }

    // ===== UPDATE OPERATION =====

    /**
     * Cập nhật thông tin phòng (PUT - full update)
     * 
     * Cập nhật toàn bộ thông tin phòng:
     * - roomNumber, partnerId, roomTypeId, roomFloor
     * - roomViewType, roomDescription, status
     * 
     * Lưu ý:
     * - partnerId: Không thể thay đổi (phòng thuộc partner cố định)
     * - RoomType: Có thể cập nhật, sẽ kiểm tra tồn tại
     * - Status: Cập nhật trạng thái (dùng PATCH /status để chỉ update status)
     * 
     * @param id      ID phòng (phải > 0)
     * @param request DTO chứa thông tin cập nhật
     * @throws ResourceNotFoundException Nếu phòng hoặc RoomType không tồn tại
     * @throws InvalidDataException      Nếu dữ liệu không hợp lệ
     * 
     *                                   HTTP Status: 200 OK
     */
    @PutMapping("/{id}")
    public ResponseData<Void> updateRoom(@PathVariable @Min(1) Integer id,
            @Valid @RequestBody RoomRequestDTO request) {
        log.info("Updating room ID: {} with new data - number: {}, floor: {}",
                id, request.getRoomNumber());

        roomService.updateRoom(id, request);

        log.info("Room ID {} updated successfully", id);
        return new ResponseData<>(HttpStatus.OK.value(), "Room updated successfully");
    }

    // ===== DELETE OPERATION =====

    /**
     * Xóa phòng (hard delete)
     * 
     * Lưu ý quan trọng:
     * - Xóa phòng sẽ xóa toàn bộ dữ liệu của phòng
     * - Nếu có booking liên quan: xem xét soft delete hoặc cascade rules
     * - Phòng phải tồn tại mới có thể xóa
     * 
     * @param id ID phòng (phải > 0)
     * @throws ResourceNotFoundException Nếu phòng không tồn tại
     * 
     *                                   HTTP Status: 204 No Content
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseData<Void> deleteRoom(@PathVariable @Min(1) Integer id) {
        log.info("Deleting room ID: {}", id);
        roomService.deleteRoom(id);
        log.info("Room ID {} deleted successfully", id);
        return new ResponseData<>(HttpStatus.NO_CONTENT.value(), "Room deleted successfully");
    }

    // ===== PARTIAL UPDATE =====

    /**
     * Cập nhật CHỈ trạng thái phòng (PATCH - partial update)
     * 
     * Chỉ thay đổi status, bỏ qua các trường khác
     * 
     * Trạng thái hợp lệ:
     * - AVAILABLE: Phòng sẵn sàng cho khách đặt
     * - BOOKED: Phòng đã được đặt (booking active)
     * - MAINTENANCE: Phòng đang bảo trì (cần sửa chữa)
     * - UNAVAILABLE: Phòng tạm thời không khả dụng (khác BOOKED)
     * 
     * Validation nghiệp vụ:
     * - Không thể chuyển từ BOOKED → AVAILABLE trực tiếp
     * (phải hủy booking qua booking endpoint)
     * 
     * @param id     ID phòng (phải > 0)
     * @param status Giá trị trạng thái mới (AVAILABLE, BOOKED, MAINTENANCE,
     *               UNAVAILABLE)
     * @throws ResourceNotFoundException Nếu phòng không tồn tại
     * @throws InvalidDataException      Nếu trạng thái không hợp lệ hoặc chuyển đổi
     *                                   bị cấm
     * 
     *                                   HTTP Status: 200 OK
     */
    @PatchMapping("/{id}/status")
    public ResponseData<Void> updateRoomStatus(
            @PathVariable @Min(1) Integer id,
            @RequestParam String status) {

        log.info("Updating room ID: {} status to: {}", id, status);

        try {
            RoomStatus roomStatus = RoomStatus.valueOf(status.toUpperCase());
            roomService.updateRoomStatus(id, roomStatus);
            log.info("Room ID {} status changed to {}", id, roomStatus);
            return new ResponseData<>(HttpStatus.OK.value(), "Room status updated successfully");
        } catch (IllegalArgumentException e) {
            log.warn("Invalid room status value: {}", status);
            return new ResponseData<>(HttpStatus.BAD_REQUEST.value(),
                    "Invalid room status: " + status + ". Valid values: AVAILABLE, BOOKED, MAINTENANCE, UNAVAILABLE");
        }
    }
}
