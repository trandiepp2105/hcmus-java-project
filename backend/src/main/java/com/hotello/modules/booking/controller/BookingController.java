package com.hotello.modules.booking.controller;

import com.hotello.modules.booking.dto.request.BookingRequest;
import com.hotello.modules.booking.dto.request.PriceCalculationRequest;
import com.hotello.modules.booking.dto.response.BookingResponse;
import com.hotello.modules.booking.dto.response.PriceCalculationResponse;
import com.hotello.modules.booking.service.BookingService;
import com.hotello.common.response.ApiResponse;
import com.hotello.common.constant.BookingStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller cho quản lý Booking
 * Base URL: /booking
 * 
 * Cung cấp các API endpoints cho CRUD operations trên booking:
 * - GET /booking: Lấy danh sách bookings với filter
 * - GET /booking/{id}: Lấy chi tiết một booking
 * - POST /booking: Tạo booking mới
 * - PUT /booking/{id}: Cập nhật booking
 * - DELETE /booking/{id}: Xóa booking
 * 
 * Tất cả response đều được wrap trong ApiResponse
 */
@RestController
@RequestMapping("/api/booking")
@RequiredArgsConstructor
@Tag(name = "Booking Management", description = "APIs quản lý đặt phòng - tạo, xem, sửa, xóa booking")
public class BookingController {

    private final BookingService bookingService;

    /**
     * GET /booking - Lấy danh sách tất cả bookings với filter tùy chọn
     * 
     * @param status Trạng thái booking (optional): Pending, Confirmed, Cancelled,
     *               Completed
     * @param userID ID của user (optional)
     * @param date   Ngày đặt phòng (optional)
     * @return 200 OK với danh sách BookingResponse
     */
    @Operation(summary = "Lấy danh sách bookings", description = "Trả về danh sách tất cả bookings, có thể lọc theo status, userID hoặc date")
    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAllBookings(
            @Parameter(description = "Trạng thái: PENDING, CONFIRMED, CANCELLED, COMPLETED") @RequestParam(required = false) BookingStatus status,
            @Parameter(description = "ID người dùng") @RequestParam(required = false) Integer userID,
            @Parameter(description = "Ngày đặt phòng (format: yyyy-MM-dd)") @RequestParam(required = false) LocalDate date) {
        List<BookingResponse> response = bookingService.getAllBookings(status, userID, date);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /booking/{id} - Lấy chi tiết một booking theo ID
     * 
     * @param id ID của booking
     * @return 200 OK với BookingResponse
     * @throws IllegalArgumentException nếu không tìm thấy booking (xử lý bởi
     *                                  GlobalExceptionHandler)
     */
    @Operation(summary = "Lấy booking theo ID", description = "Trả về thông tin chi tiết của một booking")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(
            @Parameter(description = "ID của booking", required = true) @PathVariable Integer id) {
        BookingResponse response = bookingService.getBookingById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * POST /booking - Tạo booking mới
     * 
     * @param request BookingRequest đã được validate (@Valid)
     * @return 201 CREATED với BookingResponse (bao gồm ID vừa tạo)
     */
    @Operation(summary = "Tạo booking mới", description = "Tạo đơn đặt phòng mới với thông tin user, partner, payment và items")
    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Thông tin booking mới", required = true) @Valid @RequestBody BookingRequest request) {
        BookingResponse response = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Booking created successfully"));
    }

    /**
     * PUT /booking/{id} - Cập nhật booking
     * 
     * @param id      ID của booking cần update
     * @param request BookingRequest với dữ liệu mới (partial update)
     * @return 200 OK với BookingResponse đã cập nhật
     */
    @Operation(summary = "Cập nhật booking", description = "Cập nhật thông tin booking (partial update - chỉ update các field không null)")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> updateBooking(
            @Parameter(description = "ID của booking", required = true) @PathVariable Integer id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Dữ liệu cập nhật") @Valid @RequestBody BookingRequest request) {
        BookingResponse response = bookingService.updateBooking(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Booking updated successfully"));
    }

    /**
     * DELETE /booking/{id} - Xóa booking
     * 
     * @param id ID của booking cần xóa
     * @return 200 OK với message thành công
     */
    @Operation(summary = "Xóa booking", description = "Xóa một booking khỏi hệ thống")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBooking(
            @Parameter(description = "ID của booking", required = true) @PathVariable Integer id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Booking deleted successfully"));
    }

    /**
     * POST /booking/calculate-price - Tính toán giá booking
     * 
     * @param request PriceCalculationRequest chứa thông tin để tính giá
     * @return 200 OK với PriceCalculationResponse
     */
    @Operation(summary = "Tính toán giá booking", description = "Tính toán tổng giá booking bao gồm thuế, phí và các dịch vụ thêm")
    @PostMapping("/calculate-price")
    public ResponseEntity<ApiResponse<PriceCalculationResponse>> calculatePrice(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Thông tin tính giá", required = true) @RequestBody PriceCalculationRequest request) {
        PriceCalculationResponse response = bookingService.calculatePrice(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
