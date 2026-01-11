package com.hotello.modules.partner.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response DTO for partner information
 * Includes embedded address fields from Goong.io
 */
@Data
@Builder
public class PartnerResponse {
    private Integer partnerId;
    private String partnerName;
    private String description;
    private String contactEmail;
    private String contactPhone;
    private String status;
    private LocalDate createdAt;

    // ==================== Image ====================
    private String primaryImageUrl;

    // ==================== Address Fields ====================
    private String fullAddress;
    private String placeId;
    private Double latitude;
    private Double longitude;
    private String province;
    private String district;
    private String ward;

    // ==================== Room Pricing & Availability ====================
    private BigDecimal basePrice; // Giá gốc (gạch ngang)
    private BigDecimal discountedPrice; // Giá đã giảm (màu đỏ)
    private BigDecimal totalPriceWithTax; // Tổng tiền bao gồm thuế
    private Integer roomsNeeded; // Số phòng cần để chứa đủ guests
    private Integer availableRooms; // Số phòng còn trống của loại này
    private String roomTypeName; // Tên loại phòng rẻ nhất
    private Double rating;
    private Long reviewCount;

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Long getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Long reviewCount) {
        this.reviewCount = reviewCount;
    }
}
