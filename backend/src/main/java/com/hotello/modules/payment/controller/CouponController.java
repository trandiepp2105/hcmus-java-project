package com.hotello.modules.payment.controller;

import com.hotello.modules.payment.dto.request.CouponRequest;
import com.hotello.modules.payment.dto.response.CouponResponse;
import com.hotello.modules.payment.service.CouponService;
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
 * REST Controller cho quản lý Coupon (mã giảm giá)
 * Base URL: /coupon
 * 
 * Quản lý các mã giảm giá có thể áp dụng cho booking
 * Mỗi coupon có code unique, discount và expiry date
 */
@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
@Tag(name = "Coupon Management", description = "APIs quản lý mã giảm giá")
public class CouponController {

    private final CouponService couponService;

    /**
     * Lấy danh sách mã giảm giá (có thể tìm theo code)
     * 
     * @param code Mã coupon cần tìm (optional, nếu null sẽ trả về tất cả)
     * @return Danh sách coupon với isValid đã được tính
     */
    @Operation(summary = "Lấy danh sách coupons", description = "Trả về tất cả coupons hoặc tìm kiếm theo mã code. Response bao gồm trường isValid (còn hiệu lực hay không)")
    @GetMapping
    public ResponseEntity<ApiResponse<List<CouponResponse>>> getAllCoupons(
            @Parameter(description = "Mã coupon cần tìm") @RequestParam(required = false) String code) {
        List<CouponResponse> response = couponService.getAllCoupons(code);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Lấy thông tin coupon theo ID
     * 
     * @param id ID coupon cần lấy
     * @return Thông tin coupon với isValid đã được tính
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Lấy coupon theo ID", description = "Trả về chi tiết một coupon theo ID, bao gồm trường isValid (còn hiệu lực hay không)")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CouponResponse>> getCouponById(@PathVariable Integer id) {
        CouponResponse response = couponService.getCouponById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Tạo coupon mới
     * 
     * @param request Dữ liệu coupon (code unique, discount, expiryDate)
     * @return Coupon vừa tạo với HTTP 201 CREATED
     * @throws IllegalArgumentException Nếu code đã tồn tại
     */
    @Operation(summary = "Tạo coupon mới", description = "Tạo một mã giảm giá mới với code, discount và expiryDate")
    @PostMapping
    public ResponseEntity<ApiResponse<CouponResponse>> createCoupon(
            @Valid @RequestBody CouponRequest request) {
        CouponResponse response = couponService.createCoupon(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Coupon created successfully"));
    }

    /**
     * Cập nhật coupon (chỉ discount và expiryDate, KHÔNG sửa code)
     * 
     * @param id      ID coupon cần cập nhật
     * @param request Dữ liệu mới (chỉ discount/expiryDate, code bị bỏ qua)
     * @return Coupon đã cập nhật
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Cập nhật coupon", description = "Cập nhật thông tin coupon (chỉ được sửa discount và expiryDate, không được sửa code)")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CouponResponse>> updateCoupon(
            @PathVariable Integer id,
            @Valid @RequestBody CouponRequest request) {
        CouponResponse response = couponService.updateCoupon(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Coupon updated successfully"));
    }

    /**
     * Xóa coupon
     * CHÚ Ý: Chỉ xóa coupon chưa được sử dụng trong bất kỳ booking nào
     * 
     * @param id ID coupon cần xóa
     * @return Thông báo xóa thành công
     * @throws IllegalArgumentException Nếu không tìm thấy
     */
    @Operation(summary = "Xóa coupon", description = "Xóa một coupon khỏi hệ thống (chỉ xóa được coupon chưa được sử dụng trong booking nào)")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCoupon(@PathVariable Integer id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Coupon deleted successfully"));
    }
}
