package com.hotello.modules.hotel.dto.response;

import lombok.*;
import com.hotello.modules.hotel.util.RoomStatus;
import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * DTO trả về thông tin chi tiết phòng
 * Chứa thông tin từ 3 nguồn: Room, Partner (Khách sạn), RoomType
 * 
 * Ví dụ response:
 * {
 *   "roomId": 15,
 *   "roomNumber": "101",
 *   "roomFloor": 1,
 *   "roomViewType": "Sea View",
 *   "roomDescription": "Deluxe room with balcony",
 *   "status": "AVAILABLE",
 *   "partnerId": 1,
 *   "partnerName": "Hotel Grand",
 *   "roomTypeId": 5,
 *   "roomTypeName": "VIP Room",
 *   "roomTypePrice": 150.00,
 *   "roomTypeCapacity": 2,
 *   "roomTypeSize": 35.50,
 *   "roomTypeDescription": "Luxury room with premium amenities",
 *   "createdDate": "2025-01-15",
 *   "lastUpdated": "2025-01-18"
 * }
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponseDTO {
    
    // ===== Thông tin phòng cơ bản =====
    
    /**
     * ID duy nhất của phòng (Primary Key)
     */
    private Integer roomId;
    
    /**
     * Số phòng, ví dụ: "101", "202", "A101"
     */
    private String roomNumber;
    
    /**
     * Tầng của phòng (0 = tầng trệt, 1 = lầu 1, ...)
     */
    private Short roomFloor;
    
    /**
     * Loại view: Sea View, Garden View, City View, etc.
     */
    private String roomViewType;
    
    /**
     * Mô tả chi tiết về phòng
     */
    private String roomDescription;
    
    /**
     * Trạng thái hiện tại: AVAILABLE, BOOKED, MAINTENANCE, UNAVAILABLE
     */
    private RoomStatus status;
    
    // ===== Thông tin khách sạn (Partner) =====
    
    /**
     * ID khách sạn chủ sở hữu phòng
     */
    private Integer partnerId;
    
    /**
     * Tên khách sạn
     */
    private String partnerName;
    
    // ===== Thông tin loại phòng (RoomType) =====
    
    /**
     * ID loại phòng
     */
    private Integer roomTypeId;
    
    /**
     * Tên loại phòng (VIP Room, Standard Room, etc.)
     */
    private String roomTypeName;
    
    /**
     * Giá tiêu chuẩn của loại phòng này
     */
    private BigDecimal roomTypePrice;
    
    /**
     * Sức chứa (số khách) của loại phòng
     */
    private Short roomTypeCapacity;
    
    /**
     * Diện tích (m²) của loại phòng
     */
    private BigDecimal roomTypeSize;
    
    /**
     * Mô tả chi tiết về loại phòng
     */
    private String roomTypeDescription;
    
    // ===== Thời gian =====
    
    /**
     * Ngày tạo phòng
     */
    private LocalDate createdDate;
    
    /**
     * Ngày cập nhật lần cuối
     */
    private LocalDate lastUpdated;
}