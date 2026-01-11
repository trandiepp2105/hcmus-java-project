package com.hotello.modules.hotel.service;

import com.hotello.common.dto.response.PageResponse;
import com.hotello.modules.hotel.dto.request.RoomTypeRequestDTO;
import com.hotello.modules.hotel.dto.response.RoomTypeResponseDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service quản lý loại phòng
 * Cung cấp các phương thức CRUD, tìm kiếm, và thống kê loại phòng
 */
public interface RoomTypeService {

    // ===== CRUD Operations =====
    Integer createRoomType(RoomTypeRequestDTO request);

    RoomTypeResponseDTO getRoomTypeById(Integer id);

    PageResponse<List<RoomTypeResponseDTO>> getAllRoomTypes(Short capacity, int pageNo, int pageSize);

    void updateRoomType(Integer id, RoomTypeRequestDTO request);

    void deleteRoomType(Integer id);

    // ===== Tìm kiếm theo giá tiền =====
    /**
     * Tìm loại phòng theo khoảng giá
     * Ví dụ: Tìm phòng từ 100$ đến 500$
     */
    List<RoomTypeResponseDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Tìm loại phòng rẻ nhất
     */
    Optional<RoomTypeResponseDTO> findCheapestRoomType();

    /**
     * Tìm loại phòng đắt nhất
     */
    Optional<RoomTypeResponseDTO> findMostExpensiveRoomType();

    // ===== Tìm kiếm theo dung tích =====
    /**
     * Tìm loại phòng theo số lượng người
     */
    List<RoomTypeResponseDTO> findByCapacity(Short capacity);

    /**
     * Tìm loại phòng cho nhóm >= X người
     */
    List<RoomTypeResponseDTO> findByCapacityGreaterOrEqual(Short minCapacity);

    // ===== Tìm kiếm theo kích thước =====
    /**
     * Tìm loại phòng theo kích thước phòng (m²)
     */
    List<RoomTypeResponseDTO> findByMinimumSize(BigDecimal minSize);

    // ===== Tìm kiếm theo tên (Search) =====
    /**
     * Tìm kiếm loại phòng theo keyword
     * Tìm trong tên và mô tả
     */
    List<RoomTypeResponseDTO> searchByKeyword(String keyword);

    // ===== Thống kê phòng =====
    /**
     * Đếm số lượng Room của một loại phòng
     */
    long countRoomsInType(Integer roomTypeId);

    /**
     * Kiểm tra loại phòng có Room hay không
     */
    boolean hasRooms(Integer roomTypeId);

    /**
     * Lấy loại phòng có sẵn Room (có ít nhất 1 phòng)
     * Dùng để hiển thị danh sách phòng có thể đặt
     */
    List<RoomTypeResponseDTO> findRoomTypesWithAvailableRooms();

    /**
     * Lấy loại phòng không có Room
     * Dùng để quản lý và xóa dữ liệu không dùng
     */
    List<RoomTypeResponseDTO> findRoomTypesWithoutRooms();

    // ===== Thống kê theo Partner =====
    /**
     * Đếm loại phòng được cung cấp bởi khách sạn
     */
    long countRoomTypesOfPartner(Integer partnerId);

    /**
     * Lấy loại phòng của khách sạn
     */
    List<RoomTypeResponseDTO> getRoomTypesOfPartner(Integer partnerId);

    /**
     * Lấy loại phòng của khách sạn kèm giá (theo số đêm và khách)
     */
    List<RoomTypeResponseDTO> getRoomTypesOfPartnerWithPricing(Integer partnerId, Integer guestCount, Integer nights);

    /**
     * Đếm số khách sạn cung cấp loại phòng
     */
    long countPartnersProvidingType(Integer roomTypeId);

    // ===== Thống kê Room theo trạng thái =====
    /**
     * Đếm Room khả dụng của loại phòng
     */
    long countAvailableRoomsInType(Integer roomTypeId);

    /**
     * Đếm Room đã đặt của loại phòng
     */
    long countBookedRoomsInType(Integer roomTypeId);

    /**
     * Lấy loại phòng phổ biến nhất (có nhiều Room nhất)
     */
    Optional<RoomTypeResponseDTO> findMostPopularRoomType();
}