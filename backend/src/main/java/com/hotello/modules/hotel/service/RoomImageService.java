package com.hotello.modules.hotel.service;

import com.hotello.modules.hotel.dto.request.RoomImageRequestDTO;
import com.hotello.modules.hotel.dto.response.RoomImageResponseDTO;

import java.util.List;

/**
 * Service quản lý hình ảnh phòng
 * Cung cấp các phương thức CRUD và thống kê liên quan đến ảnh phòng
 */
public interface RoomImageService {
    
    // ===== CRUD Operations =====
    // POST /api/v1/hotels/rooms/{roomId}/images
    Integer addImageToRoom(Integer roomId, RoomImageRequestDTO request);

    // GET /api/v1/hotels/rooms/{roomId}/images
    List<RoomImageResponseDTO> getImagesByRoomId(Integer roomId);

    // GET /api/v1/hotels/rooms/{roomId}/images/{imageId}
    RoomImageResponseDTO getImageDetail(Integer roomId, Integer imageId);

    // PUT /api/v1/hotels/rooms/{roomId}/images/{imageId}
    void updateRoomImage(Integer roomId, Integer imageId, RoomImageRequestDTO request);

    // DELETE /api/v1/hotels/rooms/{roomId}/images/{imageId}
    void deleteRoomImage(Integer roomId, Integer imageId);
    
    // ===== Thống kê ảnh =====
    /**
     * Đếm tổng ảnh của một phòng
     */
    long countImagesByRoom(Integer roomId);
    
    /**
     * Đếm ảnh chính của một phòng
     * Phòng phải có đúng 1 ảnh chính
     */
    long countPrimaryImages(Integer roomId);
    
    /**
     * Đếm ảnh phụ (không chính) của một phòng
     */
    long countSecondaryImages(Integer roomId);
    
    /**
     * Kiểm tra phòng có ảnh chính không
     * Dùng để validate dữ liệu
     */
    boolean hasPrimaryImage(Integer roomId);
    
    /**
     * Tìm ảnh theo loại ảnh
     * Ví dụ: loại ảnh "FLOOR_PLAN", "BATHROOM", "BEDROOM"
     */
    List<RoomImageResponseDTO> getImagesByType(Integer roomId, String imageType);
    
    /**
     * Đếm ảnh theo loại
     */
    long countImagesByType(Integer roomId, String imageType);
    
    // ===== Thống kê theo Partner =====
    /**
     * Đếm tổng ảnh của tất cả phòng trong một khách sạn
     */
    long countTotalImagesByPartner(Integer partnerId);
    
    /**
     * Lấy tất cả ảnh chính của khách sạn
     * Dùng để hiển thị preview danh sách phòng
     */
    List<RoomImageResponseDTO> getPrimaryImagesByPartner(Integer partnerId);
    
    // ===== Kiểm tra & Validate dữ liệu =====
    /**
     * Tìm các phòng có lỗi: nhiều ảnh chính (phải fix)
     */
    List<Integer> findRoomsWithMultiplePrimaryImages();
    
    /**
     * Đếm phòng không có ảnh
     */
    long countRoomsWithoutImages();
    
    /**
     * Xóa tất cả ảnh của một phòng (cascade)
     * Dùng khi xóa phòng
     */
    void deleteAllImagesByRoom(Integer roomId);
}