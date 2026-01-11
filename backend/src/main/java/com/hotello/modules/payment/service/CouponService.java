package com.hotello.modules.payment.service;

import com.hotello.modules.payment.dto.request.CouponRequest;
import com.hotello.modules.payment.dto.response.CouponResponse;

import java.util.List;

/**
 * Service interface cho quản lý Coupon
 * Định nghĩa các phương thức CRUD và logic nghiệp vụ cho coupon
 */
public interface CouponService {

    /** Tạo coupon mới (validate code uniqueness) */
    CouponResponse createCoupon(CouponRequest request);

    /** Lấy coupon theo ID (với isValid đã được tính) */
    CouponResponse getCouponById(Integer couponId);

    /** Lấy danh sách coupon (có thể tìm theo code) */
    List<CouponResponse> getAllCoupons(String code);

    /** Cập nhật coupon (chỉ discount và expiryDate) */
    CouponResponse updateCoupon(Integer couponId, CouponRequest request);

    /** Xóa coupon */
    void deleteCoupon(Integer couponId);
}
