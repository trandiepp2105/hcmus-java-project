package com.hotello.modules.hotel.service.impl;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hotello.modules.hotel.dto.request.RoomImageRequestDTO;
import com.hotello.modules.hotel.dto.response.RoomImageResponseDTO;
import com.hotello.modules.hotel.exception.ResourceNotFoundException;
import com.hotello.modules.hotel.exception.InvalidDataException;
import com.hotello.modules.hotel.model.Room;
import com.hotello.modules.hotel.model.RoomImage;
import com.hotello.modules.hotel.repository.RoomImageRepository;
import com.hotello.modules.hotel.repository.RoomRepository;
import com.hotello.modules.hotel.service.RoomImageService;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomImageServiceImpl implements RoomImageService {

    private final RoomImageRepository roomImageRepository;
    private final RoomRepository roomRepository; 
    
    // Phương thức tiện ích để ánh xạ Entity sang DTO
    private RoomImageResponseDTO mapToDTO(RoomImage image) {
        return RoomImageResponseDTO.builder()
                .id(image.getId())
                .imageUrl(image.getImageUrl())
                .isPrimary(image.getIsPrimary())
                .imageCaption(image.getImageCaption())
                .imageType(image.getImageType())
                .uploadDate(image.getUploadDate())
                .build();
    }
    
    /**
     * Kiểm tra Room có tồn tại không.
     */
    private Room getRoomOrThrow(Integer roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));
    }

    @Override
    @Transactional
    public Integer addImageToRoom(Integer roomId, RoomImageRequestDTO request) {
        Room room = getRoomOrThrow(roomId);
        
        // LOGIC QUẢN LÝ isPrimary: Nếu ảnh mới được đặt là chính (true), ảnh chính cũ phải được tắt.
        if (Boolean.TRUE.equals(request.getIsPrimary())) {
            // Tìm ảnh chính cũ và cập nhật IsPrimary = false
            roomImageRepository.findByRoom_IdAndIsPrimaryIsTrue(roomId).ifPresent(oldPrimary -> {
                oldPrimary.setIsPrimary(false);
                roomImageRepository.save(oldPrimary);
                log.info("Old primary image {} set to non-primary for Room {}", oldPrimary.getId(), roomId);
            });
        }
        
        RoomImage newImage = RoomImage.builder()
                .room(room)
                .imageUrl(request.getImageUrl())
                .isPrimary(request.getIsPrimary())
                .imageCaption(request.getImageCaption())
                .imageType(request.getImageType())
                .uploadDate(LocalDate.now())
                .build();

        return roomImageRepository.save(newImage).getId();
    }

    @Override
    public List<RoomImageResponseDTO> getImagesByRoomId(Integer roomId) {
        // Chỉ cần kiểm tra Room có tồn tại (sử dụng getRoomOrThrow)
        getRoomOrThrow(roomId); 
        
        return roomImageRepository.findAllByRoom_Id(roomId).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public RoomImageResponseDTO getImageDetail(Integer roomId, Integer imageId) {
        // Validate input parameters
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        if (imageId == null || imageId <= 0) {
            throw new InvalidDataException("Image ID must be greater than 0");
        }
        
        // Tìm ảnh theo ID và kiểm tra nó có thuộc về Room này không
        RoomImage image = roomImageRepository.findById(imageId)
            .filter(img -> img.getRoom() != null && img.getRoom().getId().equals(roomId))
            .orElseThrow(() -> new ResourceNotFoundException("Image ID " + imageId + " not found for Room ID " + roomId));
            
        return mapToDTO(image);
    }

    @Override
    @Transactional
    public void updateRoomImage(Integer roomId, Integer imageId, RoomImageRequestDTO request) {
        // Validate input parameters
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        if (imageId == null || imageId <= 0) {
            throw new InvalidDataException("Image ID must be greater than 0");
        }
        if (request == null) {
            throw new InvalidDataException("Request body cannot be null");
        }
        
        RoomImage image = roomImageRepository.findById(imageId)
            .filter(img -> img.getRoom() != null && img.getRoom().getId().equals(roomId))
            .orElseThrow(() -> new ResourceNotFoundException("Image ID " + imageId + " not found for Room ID " + roomId));
            
        // LOGIC QUẢN LÝ isPrimary TƯƠNG TỰ ADD:
        if (Boolean.TRUE.equals(request.getIsPrimary()) && !image.getIsPrimary()) {
            // Nếu muốn đặt ảnh này là chính (và nó chưa phải là chính)
            roomImageRepository.findByRoom_IdAndIsPrimaryIsTrue(roomId).ifPresent(oldPrimary -> {
                oldPrimary.setIsPrimary(false);
                roomImageRepository.save(oldPrimary);
                log.info("Updated old primary image {} to non-primary.", oldPrimary.getId());
            });
        } else if (Boolean.FALSE.equals(request.getIsPrimary()) && image.getIsPrimary()) {
            // Nếu đang tắt cờ chính của ảnh, cần cảnh báo (hoặc thêm logic chọn ảnh chính mới)
            log.warn("Primary image {} for Room {} is being set to non-primary. Room will have no primary image.", imageId, roomId);
        }
        
        image.setImageUrl(request.getImageUrl());
        image.setIsPrimary(request.getIsPrimary());
        image.setImageCaption(request.getImageCaption());
        image.setImageType(request.getImageType());
        // Không cần cập nhật uploadDate

        roomImageRepository.save(image);
    }

    @Override
    public void deleteRoomImage(Integer roomId, Integer imageId) {
        // Validate input parameters
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        if (imageId == null || imageId <= 0) {
            throw new InvalidDataException("Image ID must be greater than 0");
        }
        
        RoomImage image = roomImageRepository.findById(imageId)
            .filter(img -> img.getRoom() != null && img.getRoom().getId().equals(roomId))
            .orElseThrow(() -> new ResourceNotFoundException("Image ID " + imageId + " not found for Room ID " + roomId));

        // Không cần logic đặc biệt cho xóa, chỉ cần log nếu ảnh chính bị xóa.
        if (Boolean.TRUE.equals(image.getIsPrimary())) {
            log.warn("Primary image {} for Room {} is being deleted.", imageId, roomId);
        }

        roomImageRepository.delete(image);
    }

    // ===== Thống kê ảnh =====
    @Override
    @Transactional(readOnly = true)
    public long countImagesByRoom(Integer roomId) {
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        return roomImageRepository.countByRoom_Id(roomId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countPrimaryImages(Integer roomId) {
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        return roomImageRepository.countPrimaryImagesByRoom(roomId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countSecondaryImages(Integer roomId) {
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        return roomImageRepository.countSecondaryImagesByRoom(roomId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasPrimaryImage(Integer roomId) {
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        return roomImageRepository.countPrimaryImagesInRoom(roomId) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomImageResponseDTO> getImagesByType(Integer roomId, String imageType) {
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        if (imageType == null || imageType.trim().isEmpty()) {
            throw new InvalidDataException("Image type cannot be empty");
        }
        
        getRoomOrThrow(roomId); // Validate room exists
        return roomImageRepository.findAllByRoom_RoomIdAndImageType(roomId, imageType).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countImagesByType(Integer roomId, String imageType) {
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        if (imageType == null || imageType.trim().isEmpty()) {
            throw new InvalidDataException("Image type cannot be empty");
        }
        
        return roomImageRepository.countByRoom_RoomIdAndImageType(roomId, imageType);
    }

    // ===== Thống kê theo Partner =====
    @Override
    @Transactional(readOnly = true)
    public long countTotalImagesByPartner(Integer partnerId) {
        if (partnerId == null || partnerId <= 0) {
            throw new InvalidDataException("Partner ID must be greater than 0");
        }
        log.info("Counting total images for partner {}", partnerId);
        return roomImageRepository.countTotalImagesByPartner(partnerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomImageResponseDTO> getPrimaryImagesByPartner(Integer partnerId) {
        if (partnerId == null || partnerId <= 0) {
            throw new InvalidDataException("Partner ID must be greater than 0");
        }
        log.info("Getting primary images for partner {}", partnerId);
        return roomImageRepository.findAllPrimaryImagesByPartner(partnerId).stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ===== Kiểm tra & Validate dữ liệu =====
    @Override
    @Transactional(readOnly = true)
    public List<Integer> findRoomsWithMultiplePrimaryImages() {
        log.warn("Searching for rooms with multiple primary images (data integrity check)");
        return roomImageRepository.findRoomsWithMultiplePrimaryImages();
    }

    @Override
    @Transactional(readOnly = true)
    public long countRoomsWithoutImages() {
        log.info("Counting rooms without images");
        return roomImageRepository.countRoomsWithoutImages();
    }

    @Override
    @Transactional
    public void deleteAllImagesByRoom(Integer roomId) {
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        
        getRoomOrThrow(roomId); // Validate room exists
        log.info("Deleting all images for room {}", roomId);
        roomImageRepository.deleteAllByRoom_RoomId(roomId);
        log.info("Successfully deleted all images for room {}", roomId);
    }
}