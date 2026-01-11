package com.hotello.modules.hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.hotello.modules.hotel.model.RoomImage;

import java.util.List;
import java.util.Optional;

/**
 * Repository cho RoomImage - Quản lý hình ảnh phòng
 * Cung cấp các phương thức truy vấn tối ưu cho quản lý ảnh phòng
 */
@Repository
public interface RoomImageRepository extends JpaRepository<RoomImage, Integer>, JpaSpecificationExecutor<RoomImage> {

        // ===== Tìm kiếm cơ bản =====
        // Tìm kiếm tất cả ảnh của một Room
        List<RoomImage> findAllByRoom_Id(Integer roomId);

        // Tìm ảnh chính (IsPrimary = true) của một Room
        Optional<RoomImage> findByRoom_IdAndIsPrimaryIsTrue(Integer roomId);

        // Kiểm tra xem một ảnh cụ thể có phải là ảnh chính của Room đó không
        boolean existsByRoom_IdAndIdAndIsPrimaryIsTrue(Integer roomId, Integer imageId);

        // ===== Đếm ảnh =====
        // Đếm tất cả ảnh của một Room
        long countByRoom_Id(Integer roomId);

        // Đếm ảnh chính của một Room
        @Query("SELECT COUNT(ri) FROM RoomImage ri WHERE ri.room.id = :roomId AND ri.isPrimary = true")
        long countPrimaryImagesByRoom(@Param("roomId") Integer roomId);

        // Đếm ảnh phụ (không chính) của một Room
        @Query("SELECT COUNT(ri) FROM RoomImage ri WHERE ri.room.id = :roomId AND ri.isPrimary = false")
        long countSecondaryImagesByRoom(@Param("roomId") Integer roomId);

        // ===== Tìm kiếm theo loại ảnh =====
        // Lấy tất cả ảnh của Room theo loại ảnh
        @Query("SELECT ri FROM RoomImage ri WHERE ri.room.id = :roomId AND ri.imageType = :imageType")
        List<RoomImage> findAllByRoom_RoomIdAndImageType(
                        @Param("roomId") Integer roomId,
                        @Param("imageType") String imageType);

        // Đếm ảnh theo loại
        @Query("SELECT COUNT(ri) FROM RoomImage ri WHERE ri.room.id = :roomId AND ri.imageType = :imageType")
        long countByRoom_RoomIdAndImageType(
                        @Param("roomId") Integer roomId,
                        @Param("imageType") String imageType);

        // ===== Quản lý ảnh chính =====
        // Tìm tất cả ảnh chính của các Room
        @Query("SELECT ri FROM RoomImage ri WHERE ri.isPrimary = true")
        List<RoomImage> findAllPrimaryImages();

        // Kiểm tra Room có ảnh chính không
        @Query("SELECT COUNT(ri) FROM RoomImage ri WHERE ri.room.id = :roomId AND ri.isPrimary = true")
        long countPrimaryImagesInRoom(@Param("roomId") Integer roomId);

        // Xóa tất cả ảnh của một Room (cascade)
        @Transactional
        @Modifying
        @Query("DELETE FROM RoomImage ri WHERE ri.room.id = :roomId")
        void deleteAllByRoom_RoomId(@Param("roomId") Integer roomId);

        // ===== Truy vấn liên quan đến thống kê =====
        // Lấy các Room có nhiều ảnh nhất
        @Query("SELECT ri.room.id as roomId, COUNT(ri) as imageCount FROM RoomImage ri GROUP BY ri.room.id ORDER BY imageCount DESC")
        List<Object[]> findRoomsWithMostImages();

        // Đếm tổng ảnh trong hệ thống
        @Query("SELECT COUNT(ri) FROM RoomImage ri")
        long countTotalImages();

        // Đếm Room không có ảnh
        @Query("SELECT COUNT(DISTINCT r.id) FROM Room r WHERE r.id NOT IN (SELECT DISTINCT ri.room.id FROM RoomImage ri)")
        long countRoomsWithoutImages();

        // ===== Kiểm tra tính hợp lệ của dữ liệu =====
        // Tìm các Room có nhiều hơn 1 ảnh chính (lỗi dữ liệu)
        @Query("SELECT r.id FROM Room r WHERE (SELECT COUNT(ri) FROM RoomImage ri WHERE ri.room.id = r.id AND ri.isPrimary = true) > 1")
        List<Integer> findRoomsWithMultiplePrimaryImages();

        // Kiểm tra ảnh có URL hợp lệ
        @Query("SELECT ri FROM RoomImage ri WHERE ri.imageUrl LIKE :urlPattern")
        List<RoomImage> findImagesByUrlPattern(@Param("urlPattern") String urlPattern);

        // ===== Quản lý ảnh theo Room và Partner =====
        // Lấy ảnh của tất cả Room thuộc một Partner
        @Query("SELECT ri FROM RoomImage ri WHERE ri.room.partner.id = :partnerId")
        List<RoomImage> findAllImagesByPartner(@Param("partnerId") Integer partnerId);

        // Đếm tổng ảnh của tất cả Room trong một khách sạn
        @Query("SELECT COUNT(ri) FROM RoomImage ri WHERE ri.room.partner.id = :partnerId")
        long countTotalImagesByPartner(@Param("partnerId") Integer partnerId);

        // Lấy ảnh chính của tất cả Room trong khách sạn
        @Query("SELECT ri FROM RoomImage ri WHERE ri.room.partner.id = :partnerId AND ri.isPrimary = true")
        List<RoomImage> findAllPrimaryImagesByPartner(@Param("partnerId") Integer partnerId);

        // ===== Quản lý ảnh theo RoomType =====
        // Lấy ảnh của tất cả Room có loại phòng cụ thể
        @Query("SELECT ri FROM RoomImage ri WHERE ri.room.roomType.id = :roomTypeId")
        List<RoomImage> findAllImagesByRoomType(@Param("roomTypeId") Integer roomTypeId);

        // Đếm ảnh của loại phòng cụ thể
        @Query("SELECT COUNT(ri) FROM RoomImage ri WHERE ri.room.roomType.id = :roomTypeId")
        long countImagesByRoomType(@Param("roomTypeId") Integer roomTypeId);

        // Lấy ảnh chính của loại phòng
        @Query("SELECT ri FROM RoomImage ri WHERE ri.room.roomType.id = :roomTypeId AND ri.isPrimary = true")
        List<RoomImage> findPrimaryImagesByRoomType(@Param("roomTypeId") Integer roomTypeId);
}