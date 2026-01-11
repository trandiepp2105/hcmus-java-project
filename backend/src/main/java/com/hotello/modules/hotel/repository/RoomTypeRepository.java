package com.hotello.modules.hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.hotello.modules.hotel.model.RoomType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository cho RoomType - Quản lý loại phòng
 */
@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, Integer>, JpaSpecificationExecutor<RoomType> {

        // ===== Tìm kiếm theo Partner =====
        List<RoomType> findByPartner_Id(Integer partnerId);

        Optional<RoomType> findByIdAndPartner_Id(Integer id, Integer partnerId);

        long countByPartner_Id(Integer partnerId);

        // ===== Tìm kiếm theo giá tiền =====
        @Query("SELECT rt FROM RoomType rt WHERE rt.basePrice >= :minPrice AND rt.basePrice <= :maxPrice")
        List<RoomType> findByBasePriceRange(
                        @Param("minPrice") BigDecimal minPrice,
                        @Param("maxPrice") BigDecimal maxPrice);

        @Query("SELECT rt FROM RoomType rt WHERE rt.price >= :minPrice AND rt.price <= :maxPrice")
        List<RoomType> findByPriceRange(
                        @Param("minPrice") BigDecimal minPrice,
                        @Param("maxPrice") BigDecimal maxPrice);

        @Query("SELECT rt FROM RoomType rt ORDER BY rt.price ASC")
        Optional<RoomType> findCheapestRoomType();

        @Query("SELECT rt FROM RoomType rt ORDER BY rt.price DESC")
        Optional<RoomType> findMostExpensiveRoomType();

        // ===== Tìm kiếm theo dung tích (Capacity) =====
        List<RoomType> findByBaseCapacity(Integer capacity);

        List<RoomType> findByBaseCapacityGreaterThanEqual(Integer minCapacity);

        List<RoomType> findByMaxCapacityLessThanEqual(Integer maxCapacity);

        // ===== Tìm kiếm theo tên =====
        @Query("SELECT rt FROM RoomType rt WHERE rt.typeName LIKE %:keyword% OR rt.description LIKE %:keyword%")
        List<RoomType> searchByKeyword(@Param("keyword") String keyword);

        // ===== Thống kê Room =====
        @Query("SELECT COUNT(r) FROM Room r WHERE r.roomType.id = :roomTypeId")
        long countRoomsInType(@Param("roomTypeId") Integer roomTypeId);

        @Query("SELECT rt FROM RoomType rt WHERE EXISTS (SELECT r FROM Room r WHERE r.roomType.id = rt.id)")
        List<RoomType> findRoomTypesWithRooms();

        @Query("SELECT rt FROM RoomType rt WHERE NOT EXISTS (SELECT r FROM Room r WHERE r.roomType.id = rt.id)")
        List<RoomType> findRoomTypesWithoutRooms();

        @Query("SELECT COUNT(r) FROM Room r WHERE r.roomType.id = :roomTypeId AND r.status = 'AVAILABLE'")
        long countAvailableRoomsInType(@Param("roomTypeId") Integer roomTypeId);

        @Query("SELECT COUNT(r) FROM Room r WHERE r.roomType.id = :roomTypeId AND r.status = 'BOOKED'")
        long countBookedRoomsInType(@Param("roomTypeId") Integer roomTypeId);

        @Query("SELECT rt FROM RoomType rt ORDER BY (SELECT COUNT(r) FROM Room r WHERE r.roomType.id = rt.id) DESC")
        Optional<RoomType> findMostPopularRoomType();
}