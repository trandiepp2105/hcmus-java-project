package com.hotello.modules.hotel.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.hotello.modules.hotel.model.Room;
import com.hotello.modules.hotel.util.RoomStatus;

@Repository
public interface RoomRepository extends JpaRepository<Room, Integer>, JpaSpecificationExecutor<Room> {

        // ===== Phương thức tìm kiếm cơ bản =====
        Room findByRoomNumber(String roomNumber);

        // ===== Đếm phòng theo Partner (Khách sạn) =====
        long countByPartner_Id(Integer partnerId);

        // ===== Đếm phòng theo RoomType =====
        long countByRoomType_Id(Integer roomTypeID);

        // ===== Lọc theo Status =====
        List<Room> findAllByStatus(RoomStatus status);

        long countByStatus(RoomStatus status);

        // ===== Get all rooms by Partner ID =====
        List<Room> findAllByPartner_Id(Integer partnerId);

        // ===== Quản lý theo Partner & Status =====
        List<Room> findAllByPartner_IdAndStatus(Integer partnerId, RoomStatus status);

        long countByPartner_IdAndStatus(Integer partnerId, RoomStatus status);

        // ===== Quản lý theo RoomType & Status =====
        List<Room> findAllByRoomType_IdAndStatus(Integer roomTypeId, RoomStatus status);

        long countByRoomType_IdAndStatus(Integer roomTypeId, RoomStatus status);

        // ===== Quản lý phức hợp: Partner + RoomType + Status =====
        @Query("SELECT r FROM Room r WHERE r.partner.id = :partnerId AND r.roomType.id = :roomTypeId AND r.status = :status")
        List<Room> findAllByPartnerAndRoomTypeAndStatus(
                        @Param("partnerId") Integer partnerId,
                        @Param("roomTypeId") Integer roomTypeId,
                        @Param("status") RoomStatus status);

        @Query("SELECT COUNT(r) FROM Room r WHERE r.partner.id = :partnerId AND r.roomType.id = :roomTypeId AND r.status = :status")
        long countByPartnerAndRoomTypeAndStatus(
                        @Param("partnerId") Integer partnerId,
                        @Param("roomTypeId") Integer roomTypeId,
                        @Param("status") RoomStatus status);

        // ===== Lấy tất cả phòng của loại phòng trong một khách sạn =====
        List<Room> findAllByPartner_IdAndRoomType_Id(Integer partnerId, Integer roomTypeId);

        // ===== Custom query: Đếm phòng Trống/Đã đặt của loại phòng tại khách sạn =====
        @Query("SELECT COUNT(r) FROM Room r WHERE r.partner.id = :partnerId AND r.roomType.id = :roomTypeId AND r.status = 'AVAILABLE'")
        long countAvailableRoomsByPartnerAndType(
                        @Param("partnerId") Integer partnerId,
                        @Param("roomTypeId") Integer roomTypeId);

        // ===== Kiểm tra phòng Trống tại khách sạn =====
        @Query("SELECT COUNT(r) FROM Room r WHERE r.partner.id = :partnerId AND r.status IN ('AVAILABLE', 'MAINTENANCE')")
        long countAvailableOrMaintenanceRoomsByPartner(
                        @Param("partnerId") Integer partnerId);
}
