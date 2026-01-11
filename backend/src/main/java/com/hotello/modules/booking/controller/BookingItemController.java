package com.hotello.modules.booking.controller;

import com.hotello.modules.booking.dto.request.BookingItemRequest;
import com.hotello.modules.booking.dto.response.BookingItemResponse;
import com.hotello.modules.booking.service.BookingItemService;
import com.hotello.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller cho quản lý Booking Items (chi tiết phòng trong booking)
 * Base URL: /bookingitem
 * 
 * Mỗi booking có thể có nhiều booking items (nhiều phòng/dịch vụ)
 */
@RestController
@RequestMapping("/bookingitem")
@RequiredArgsConstructor
@Tag(name = "Booking Item Management", description = "APIs quản lý chi tiết phòng trong đơn đặt")
public class BookingItemController {

    private final BookingItemService bookingItemService;

    /**
     * Lấy danh sách chi tiết đặt phòng (có thể lọc theo booking hoặc phòng)
     * 
     * @param bookingID ID đơn đặt phòng (optional)
     * @param roomID    ID phòng (optional)
     * @return Danh sách chi tiết đặt phòng
     */
    @Operation(summary = "Lấy danh sách booking items", description = "Trả về chi tiết các phòng/dịch vụ trong booking, có thể lọc theo bookingID hoặc roomID")
    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingItemResponse>>> getAllBookingItems(
            @Parameter(description = "ID của booking") @RequestParam(required = false) Integer bookingID,
            @Parameter(description = "ID của phòng") @RequestParam(required = false) Integer roomID) {
        List<BookingItemResponse> response = bookingItemService.getAllBookingItems(bookingID, roomID);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Lấy chi tiết đặt phòng theo ID
     * 
     * @param id ID chi tiết cần lấy
     * @return Thông tin chi tiết đặt phòng
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Lấy chi tiết booking item theo ID", description = "Trả về thông tin chi tiết một phòng/dịch vụ trong booking theo ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingItemResponse>> getBookingItemById(@PathVariable Integer id) {
        BookingItemResponse response = bookingItemService.getBookingItemById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Tạo chi tiết đặt phòng mới (thêm phòng vào đơn)
     * 
     * @param request Dữ liệu chi tiết (bookingId, roomId, checkIn, checkOut,
     *                quantity, price)
     * @return Chi tiết vừa tạo với HTTP 201 CREATED
     * @throws IllegalArgumentException Nếu booking không tồn tại
     */
    @Operation(summary = "Tạo booking item mới", description = "Thêm phòng/dịch vụ vào đơn đặt phòng")
    @PostMapping
    public ResponseEntity<ApiResponse<BookingItemResponse>> createBookingItem(
            @Valid @RequestBody BookingItemRequest request) {
        BookingItemResponse response = bookingItemService.createBookingItem(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Booking item created successfully"));
    }

    /**
     * Cập nhật chi tiết đặt phòng (thay đổi ngày, số lượng, giá)
     * 
     * @param id      ID chi tiết cần cập nhật
     * @param request Dữ liệu mới (các field null sẽ không đổi)
     * @return Chi tiết đã cập nhật
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Cập nhật booking item", description = "Cập nhật thông tin chi tiết phòng/dịch vụ trong booking (partial update)")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingItemResponse>> updateBookingItem(
            @PathVariable Integer id,
            @Valid @RequestBody BookingItemRequest request) {
        BookingItemResponse response = bookingItemService.updateBookingItem(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Booking item updated successfully"));
    }

    /**
     * Xóa chi tiết đặt phòng (xóa phòng khỏi đơn)
     * 
     * @param id ID chi tiết cần xóa
     * @return Thông báo xóa thành công
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Xóa booking item", description = "Xóa một phòng/dịch vụ khỏi đơn đặt phòng")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBookingItem(@PathVariable Integer id) {
        bookingItemService.deleteBookingItem(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Booking item deleted successfully"));
    }
}
