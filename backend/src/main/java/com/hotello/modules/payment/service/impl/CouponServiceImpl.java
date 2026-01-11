package com.hotello.modules.payment.service.impl;

import com.hotello.modules.payment.dto.request.CouponRequest;
import com.hotello.modules.payment.dto.response.CouponResponse;
import com.hotello.modules.payment.model.Coupon;
import com.hotello.modules.payment.repository.CouponRepository;
import com.hotello.modules.payment.service.CouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service implementation cho quản lý coupon (mã giảm giá)
 * Quản lý các mã giảm giá có thể áp dụng cho booking
 * Đã refactor theo hotel module pattern:
 * - Thêm @Slf4j cho logging
 * - Thêm helper methods: getCouponOrThrow(), mapToDTO()
 * - Sử dụng IllegalArgumentException thay vì custom exception
 * - Create/Update trả về CouponResponse thay vì Integer/void
 * - Đổi discount từ Double sang BigDecimal để match Entity
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;

    /**
     * Helper method: Lấy coupon hoặc throw exception
     * 
     * @param couponId ID của coupon
     * @return Coupon entity
     * @throws IllegalArgumentException nếu không tìm thấy
     */
    private Coupon getCouponOrThrow(Integer couponId) {
        return couponRepository.findById(couponId)
                .orElseThrow(() -> new IllegalArgumentException("Coupon not found with ID: " + couponId));
    }

    /**
     * Helper method: Chuyển Entity sang DTO
     * Tự động tính toán isValid dựa trên ngày hiện tại, isActive và usage limit
     * 
     * @param coupon Entity từ database
     * @return CouponResponse DTO cho client (bao gồm isValid flag)
     */
    private CouponResponse mapToDTO(Coupon coupon) {
        LocalDate now = LocalDate.now();
        boolean isValid = coupon.getIsActive()
                && !now.isBefore(coupon.getStartDate())
                && !now.isAfter(coupon.getEndDate())
                && (coupon.getUsageLimit() == null || coupon.getUsedCount() < coupon.getUsageLimit());

        return CouponResponse.builder()
                .couponId(coupon.getId())
                .code(coupon.getCode())
                .discountType(coupon.getDiscountType())
                .discountValue(coupon.getDiscountValue())
                .minOrderValue(coupon.getMinOrderValue())
                .maxDiscount(coupon.getMaxDiscount())
                .usageLimit(coupon.getUsageLimit())
                .usedCount(coupon.getUsedCount())
                .startDate(coupon.getStartDate())
                .endDate(coupon.getEndDate())
                .isActive(coupon.getIsActive())
                .createdAt(coupon.getCreatedAt())
                .isValid(isValid)
                .build();
    }

    /**
     * Lấy danh sách tất cả coupons hoặc tìm kiếm theo code
     * Mỗi coupon sẽ tự động check isValid (còn hạn hay không)
     * 
     * @param code Mã coupon cần tìm (nếu null sẽ lấy tất cả)
     * @return List các CouponResponse với isValid flag
     */
    @Override
    public List<CouponResponse> getAllCoupons(String code) {
        log.info("Fetching coupons with filter - Code: {}", code);
        List<Coupon> coupons;

        // Tìm theo code hoặc lấy tất cả
        if (code != null) {
            coupons = couponRepository.findByCode(code)
                    .map(List::of)
                    .orElse(List.of());
        } else {
            coupons = couponRepository.findAll();
        }

        return coupons.stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * Lấy thông tin chi tiết của một coupon theo ID
     * Tự động tính toán isValid (còn hạn hay không)
     * 
     * @param couponId ID của coupon cần lấy
     * @return CouponResponse chứa đầy đủ thông tin và isValid flag
     * @throws IllegalArgumentException nếu không tìm thấy coupon
     */
    @Override
    public CouponResponse getCouponById(Integer couponId) {
        log.info("Fetching coupon with ID: {}", couponId);
        Coupon coupon = getCouponOrThrow(couponId);
        return mapToDTO(coupon);
    }

    /**
     * Tạo coupon mới
     * Validate: Coupon code phải unique (không được trùng)
     * 
     * @param request CouponRequest chứa thông tin coupon (code, discount,
     *                expiryDate)
     * @return CouponResponse với thông tin coupon vừa tạo
     * @throws IllegalArgumentException nếu coupon code đã tồn tại
     */
    @Override
    @Transactional
    public CouponResponse createCoupon(CouponRequest request) {
        log.info("Creating coupon with code: {}", request.getCode());

        // Validate: Coupon code phải unique
        if (couponRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Coupon code already exists: " + request.getCode());
        }

        Coupon coupon = new Coupon();
        coupon.setCode(request.getCode());
        coupon.setDiscountType(request.getDiscountType());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setMinOrderValue(request.getMinOrderValue());
        coupon.setMaxDiscount(request.getMaxDiscount());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setUsedCount(0);
        coupon.setStartDate(request.getStartDate());
        coupon.setEndDate(request.getEndDate());
        coupon.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        coupon.setCreatedAt(LocalDateTime.now());

        Coupon savedCoupon = couponRepository.save(coupon);
        log.info("Coupon created successfully with ID: {}", savedCoupon.getId());
        return mapToDTO(savedCoupon);
    }

    /**
     * Cập nhật thông tin coupon
     * Không cho phép sửa code (code là unique identifier)
     * Chỉ cập nhật discount và expiryDate
     * 
     * @param couponId ID của coupon cần update
     * @param request  CouponRequest chứa thông tin mới
     * @return CouponResponse với thông tin đã cập nhật
     */
    @Override
    @Transactional
    public CouponResponse updateCoupon(Integer couponId, CouponRequest request) {
        log.info("Updating coupon with ID: {}", couponId);
        Coupon coupon = getCouponOrThrow(couponId);

        // Update các fields từ request
        if (request.getDiscountType() != null)
            coupon.setDiscountType(request.getDiscountType());
        if (request.getDiscountValue() != null)
            coupon.setDiscountValue(request.getDiscountValue());
        if (request.getMinOrderValue() != null)
            coupon.setMinOrderValue(request.getMinOrderValue());
        if (request.getMaxDiscount() != null)
            coupon.setMaxDiscount(request.getMaxDiscount());
        if (request.getUsageLimit() != null)
            coupon.setUsageLimit(request.getUsageLimit());
        if (request.getStartDate() != null)
            coupon.setStartDate(request.getStartDate());
        if (request.getEndDate() != null)
            coupon.setEndDate(request.getEndDate());
        if (request.getIsActive() != null)
            coupon.setIsActive(request.getIsActive());

        Coupon updatedCoupon = couponRepository.save(coupon);
        log.info("Coupon updated successfully with ID: {}", couponId);
        return mapToDTO(updatedCoupon);
    }

    /**
     * Xóa coupon
     * Lưu ý: Chỉ xóa coupon chưa được sử dụng, nếu đã dùng nên giữ lại để tracking
     * 
     * @param couponId ID của coupon cần xóa
     * @throws IllegalArgumentException nếu coupon không tồn tại
     */
    @Override
    @Transactional
    public void deleteCoupon(Integer couponId) {
        log.info("Deleting coupon with ID: {}", couponId);
        // Validate trước khi xóa
        if (!couponRepository.existsById(couponId)) {
            throw new IllegalArgumentException("Coupon not found with ID: " + couponId);
        }
        couponRepository.deleteById(couponId);
        log.info("Coupon deleted successfully with ID: {}", couponId);
    }
}
