package com.hotello.modules.hotel.dto.response;

import lombok.*;
import java.math.BigDecimal;

/**
 * DTO để trả về thông tin chi tiết loại phòng
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomTypeResponseDTO {

    /**
     * ID duy nhất của loại phòng
     */
    private Integer id;

    /**
     * ID của partner (khách sạn) sở hữu loại phòng này
     */
    private Integer partnerId;

    /**
     * Tên partner (khách sạn)
     */
    private String partnerName;

    /**
     * Tên loại phòng (Standard, Deluxe, Suite...)
     */
    private String typeName;

    /**
     * Mô tả chi tiết về loại phòng
     */
    private String description;

    /**
     * Sức chứa cơ bản của loại phòng (số lượng người)
     */
    private Integer baseCapacity;

    /**
     * Sức chứa tối đa của loại phòng (số lượng người)
     */
    private Integer maxCapacity;

    /**
     * Giá cơ bản của loại phòng
     */
    private BigDecimal basePrice;

    /**
     * Giá bán của loại phòng
     */
    private BigDecimal price;

    /**
     * Số phòng còn trống (AVAILABLE)
     */
    private Long availableRoomCount;

    /**
     * Tổng số phòng của loại này
     */
    private Long totalRoomCount;

    /**
     * URL ảnh đại diện của loại phòng (optional)
     */
    private String imageUrl;

    /**
     * Tổng giá bao gồm thuế và phí (cho số đêm và khách)
     */
    private BigDecimal totalPriceWithTax;
}