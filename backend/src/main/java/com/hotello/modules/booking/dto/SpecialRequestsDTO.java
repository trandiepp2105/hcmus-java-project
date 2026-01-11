package com.hotello.modules.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for special requests stored as JSON in booking_item.special_requests
 * All fields are optional - only include fields with values
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpecialRequestsDTO {

    /**
     * Phòng không hút thuốc
     */
    private Boolean nonSmoking;

    /**
     * Phòng liên thông
     */
    private Boolean connectingRooms;

    /**
     * Tầng lầu cao
     */
    private Boolean highFloor;

    /**
     * Yêu cầu khác (text tự do)
     */
    private String otherRequests;

    /**
     * Giờ nhận phòng (format: HH:mm, e.g. "14:00")
     */
    private String checkInTime;

    /**
     * Giờ trả phòng (format: HH:mm, e.g. "12:00")
     */
    private String checkOutTime;
}
