package com.hotello.modules.hotel.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

/**
 * DTO để tiếp nhận yêu cầu tạo/cập nhật loại phòng
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomTypeRequestDTO {

    /**
     * ID của partner (khách sạn) sở hữu loại phòng này
     */
    @NotNull(message = "{roomtype.partnerid.notnull}")
    private Integer partnerId;

    /**
     * Tên loại phòng (Standard, Deluxe, Suite...)
     */
    @NotBlank(message = "{roomtype.name.notblank}")
    private String typeName;

    /**
     * Mô tả chi tiết về loại phòng (tùy chọn)
     */
    private String description;

    /**
     * Sức chứa cơ bản của loại phòng (số lượng người)
     */
    @NotNull(message = "{roomtype.basecapacity.notnull}")
    @Min(value = 1, message = "{roomtype.basecapacity.min}")
    private Integer baseCapacity;

    /**
     * Sức chứa tối đa của loại phòng (số lượng người)
     */
    @NotNull(message = "{roomtype.maxcapacity.notnull}")
    @Min(value = 1, message = "{roomtype.maxcapacity.min}")
    private Integer maxCapacity;

    /**
     * Giá cơ bản của loại phòng
     */
    @NotNull(message = "{roomtype.baseprice.notnull}")
    @DecimalMin(value = "0.01", inclusive = true, message = "{roomtype.baseprice.min}")
    private BigDecimal basePrice;

    /**
     * Giá bán của loại phòng
     */
    @NotNull(message = "{roomtype.price.notnull}")
    @DecimalMin(value = "0.01", inclusive = true, message = "{roomtype.price.min}")
    private BigDecimal price;
}