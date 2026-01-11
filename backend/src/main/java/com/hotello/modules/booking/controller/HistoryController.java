package com.hotello.modules.booking.controller;

import com.hotello.modules.booking.dto.request.HistoryRequest;
import com.hotello.modules.booking.dto.response.HistoryResponse;
import com.hotello.modules.booking.service.HistoryService;
import com.hotello.common.response.ApiResponse;
import com.hotello.common.constant.HistoryAction;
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
 * REST Controller cho quản lý lịch sử booking
 * Base URL: /history
 * 
 * Lưu trữ và tracking tất cả các hành động trên booking
 * (Created, Updated, Cancelled, Confirmed, etc.) để audit
 */
@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
@Tag(name = "History Tracking", description = "APIs theo dõi lịch sử thay đổi booking (audit log)")
public class HistoryController {

    private final HistoryService historyService;

    /**
     * Lấy danh sách lịch sử hành động (có thể lọc theo booking, action, date)
     * 
     * @param bookingId ID booking cần xem lịch sử (optional)
     * @param action    Loại hành động: Created, Updated, Cancelled, etc. (optional)
     * @param date      Ngày tạo lịch sử (optional)
     * @return Danh sách lịch sử (sắp xếp theo thời gian giảm dần)
     */
    @Operation(summary = "Lấy lịch sử booking", description = "Trả về audit log của các thay đổi trên booking, sắp xếp theo thời gian mới nhất")
    @GetMapping
    public ResponseEntity<ApiResponse<List<HistoryResponse>>> getAllHistory(
            @Parameter(description = "ID của booking") @RequestParam(required = false) Integer bookingId,
            @Parameter(description = "Loại hành động: CREATED, UPDATED, CANCELLED, CONFIRMED...") @RequestParam(required = false) HistoryAction action,
            @Parameter(description = "Ngày tạo lịch sử") @RequestParam(required = false) LocalDate date) {
        List<HistoryResponse> response = historyService.getAllHistory(bookingId, action, date);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Lấy một bản ghi lịch sử theo ID
     * 
     * @param id ID lịch sử cần lấy
     * @return Thông tin lịch sử
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Lấy lịch sử theo ID", description = "Trả về chi tiết một bản ghi lịch sử")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<HistoryResponse>> getHistoryById(
            @Parameter(description = "ID của lịch sử", required = true) @PathVariable Integer id) {
        HistoryResponse response = historyService.getHistoryById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Tạo bản ghi lịch sử mới (ghi lại hành động trên booking)
     * 
     * @param request Dữ liệu lịch sử (bookingId, action, note)
     * @return Lịch sử vừa tạo với HTTP 201 CREATED
     * @throws IllegalArgumentException Nếu booking không tồn tại
     */
    @Operation(summary = "Tạo bản ghi lịch sử", description = "Ghi lại một hành động đã thực hiện trên booking (tự động gán createdAt = now)")
    @PostMapping
    public ResponseEntity<ApiResponse<HistoryResponse>> createHistory(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Thông tin lịch sử (bookingId, action, note)") @Valid @RequestBody HistoryRequest request) {
        HistoryResponse response = historyService.createHistory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "History created successfully"));
    }

    /**
     * Cập nhật bản ghi lịch sử (thường chỉ sửa note)
     * 
     * @param id      ID lịch sử cần cập nhật
     * @param request Dữ liệu mới (chỉ note, không sửa action/createdAt)
     * @return Lịch sử đã cập nhật
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Cập nhật bản ghi lịch sử", description = "Chỉ cho phép cập nhật note của lịch sử, không sửa action và createdAt")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<HistoryResponse>> updateHistory(
            @PathVariable Integer id,
            @Valid @RequestBody HistoryRequest request) {
        HistoryResponse response = historyService.updateHistory(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "History updated successfully"));
    }

    /**
     * Xóa bản ghi lịch sử
     * CHÚ Ý: Không nên xóa lịch sử trong production (chỉ dùng cho testing)
     * 
     * @param id ID lịch sử cần xóa
     * @return Thông báo xóa thành công
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Xóa bản ghi lịch sử", description = "Xóa một bản ghi lịch sử khỏi hệ thống (chỉ dùng cho testing/development)")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHistory(@PathVariable Integer id) {
        historyService.deleteHistory(id);
        return ResponseEntity.ok(ApiResponse.success(null, "History deleted successfully"));
    }
}
