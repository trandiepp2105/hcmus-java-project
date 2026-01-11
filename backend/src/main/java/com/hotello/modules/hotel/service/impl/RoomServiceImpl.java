package com.hotello.modules.hotel.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hotello.common.dto.response.PageResponse;
import com.hotello.modules.hotel.dto.request.RoomRequestDTO;
import com.hotello.modules.hotel.dto.response.RoomResponseDTO;
import com.hotello.modules.hotel.exception.ResourceNotFoundException;
import com.hotello.modules.hotel.exception.InvalidDataException;
import com.hotello.modules.hotel.model.Room;
import com.hotello.modules.hotel.model.RoomType;
import com.hotello.modules.hotel.repository.RoomRepository;
import com.hotello.modules.hotel.repository.RoomTypeRepository;
import com.hotello.modules.partner.model.Partner;
import com.hotello.modules.hotel.service.RoomService;
import com.hotello.modules.hotel.util.RoomStatus;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;
    // TODO: Inject PartnerRepository từ partner module để validate Partner/Hotel
    // private final PartnerRepository partnerRepository;

    // --- Phương thức tiện ích ---
    private Room getRoomOrThrow(Integer roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));
    }

    // Mapper: Chuyển đổi Entity Room sang ResponseDTO
    private RoomResponseDTO mapToDTO(Room room) {
        return RoomResponseDTO.builder()
                .roomId(room.getId())
                .roomNumber(room.getRoomNumber())
                .roomDescription(room.getRoomDescription())
                .status(room.getStatus())
                .partnerId(room.getPartner().getId())
                .partnerName(room.getPartner().getPartnerName())
                .roomTypeId(room.getRoomType().getId())
                .roomTypeName(room.getRoomType().getTypeName())
                .roomTypePrice(room.getRoomType().getPrice())
                .roomTypeCapacity(
                        room.getRoomType().getBaseCapacity() != null ? room.getRoomType().getBaseCapacity().shortValue()
                                : null)
                .roomTypeSize(null)
                .roomTypeDescription(room.getRoomType().getDescription())
                .createdDate(room.getCreatedDate())
                .lastUpdated(room.getLastUpdated())
                .build();
    }
    // ----------------------------

    @Override
    @Transactional
    public Integer createRoom(RoomRequestDTO request) {
        log.info("Creating room with number: {} for partner/hotel ID: {}", request.getRoomNumber(),
                request.getPartnerId());

        // 1. Kiểm tra Partner (Hotel) có tồn tại không - BẮT BUỘC
        if (request.getPartnerId() == null || request.getPartnerId() <= 0) {
            throw new InvalidDataException("Partner/Hotel ID is required and must be greater than 0");
        }

        // TODO: Uncomment khi PartnerRepository được inject
        // Partner partner = partnerRepository.findById(request.getPartnerId())
        // .orElseThrow(() -> new ResourceNotFoundException("Partner/Hotel not found
        // with ID: " + request.getPartnerId()));

        Partner partner = new Partner(); // Temporary - will replace with PartnerRepository
        partner.setId(request.getPartnerId());
        log.warn("Partner validation skipped - PartnerRepository not injected yet");

        // 2. Kiểm tra RoomType có tồn tại không
        RoomType roomType = roomTypeRepository.findById(request.getRoomTypeId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("RoomType not found with ID: " + request.getRoomTypeId()));

        // 3. Chuyển đổi DTO sang Entity
        Room room = Room.builder()
                .roomNumber(request.getRoomNumber())
                .partner(partner) // Gán Partner - BẮT BUỘC
                .roomType(roomType)
                .roomDescription(request.getRoomDescription())
                .status(request.getStatus() != null ? request.getStatus() : RoomStatus.AVAILABLE)
                .createdDate(LocalDate.now())
                .lastUpdated(LocalDate.now())
                .build();

        // 4. Lưu vào DB
        Room savedRoom = roomRepository.save(room);
        log.info("Room created successfully with ID: {}", savedRoom.getId());
        return savedRoom.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponseDTO getRoomById(Integer roomId) {
        Room room = getRoomOrThrow(roomId);
        return mapToDTO(room);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<List<RoomResponseDTO>> getAllRooms(Integer roomFloor, String roomNumber, int pageNo,
            int pageSize) {
        // Validate pagination parameters
        if (pageNo < 0) {
            throw new InvalidDataException("Page number cannot be negative");
        }
        if (pageSize <= 0) {
            throw new InvalidDataException("Page size must be greater than 0");
        }
        if (pageSize > 100) {
            log.warn("Page size {} exceeds maximum (100). Limiting to 100.", pageSize);
            pageSize = 100;
        }

        // Tạo Specification (tiêu chí truy vấn) để lọc theo tầng hoặc số phòng
        Specification<Room> spec = (root, query, cb) -> {
            if (roomFloor != null && roomNumber != null) {
                return cb.and(
                        cb.equal(root.get("roomFloor"), roomFloor),
                        cb.like(root.get("roomNumber"), "%" + roomNumber + "%"));
            } else if (roomFloor != null) {
                return cb.equal(root.get("roomFloor"), roomFloor);
            } else if (roomNumber != null) {
                return cb.like(root.get("roomNumber"), "%" + roomNumber + "%");
            }
            return cb.conjunction(); // Không có tiêu chí lọc
        };

        Page<Room> roomPage = roomRepository.findAll(spec, PageRequest.of(pageNo, pageSize));

        List<RoomResponseDTO> roomDTOs = roomPage.getContent().stream()
                .map(this::mapToDTO)
                .toList();

        return PageResponse.<List<RoomResponseDTO>>builder()
                .pageNo(roomPage.getNumber())
                .pageSize(roomPage.getSize())
                .totalPage(roomPage.getTotalPages())
                .items(roomDTOs)
                .build();
    }

    @Override
    @Transactional
    public void updateRoom(Integer roomId, RoomRequestDTO request) {
        // Validate input parameters
        if (roomId == null || roomId <= 0) {
            throw new InvalidDataException("Room ID must be greater than 0");
        }
        if (request == null) {
            throw new InvalidDataException("Request body cannot be null");
        }

        log.info("Updating room ID: {}", roomId);
        Room room = getRoomOrThrow(roomId);

        // 1. Kiểm tra RoomType mới có tồn tại không (nếu có thay đổi)
        if (!room.getRoomType().getId().equals(request.getRoomTypeId())) {
            RoomType newRoomType = roomTypeRepository.findById(request.getRoomTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "RoomType not found with ID: " + request.getRoomTypeId()));
            room.setRoomType(newRoomType);
        }

        // 2. Cập nhật các trường
        room.setRoomNumber(request.getRoomNumber());
        room.setRoomDescription(request.getRoomDescription());

        // 3. Cập nhật status nếu có
        if (request.getStatus() != null) {
            room.setStatus(request.getStatus());
        }

        room.setLastUpdated(LocalDate.now());

        roomRepository.save(room);
        log.info("Room updated successfully with ID: {}", roomId);
    }

    @Override
    @Transactional
    public void deleteRoom(Integer roomId) {
        log.info("Deleting room ID: {}", roomId);
        if (!roomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException("Room not found with ID: " + roomId);
        }
        roomRepository.deleteById(roomId);
        log.info("Room deleted successfully with ID: {}", roomId);
    }

    @Override
    @Transactional
    public void updateRoomStatus(Integer roomId, RoomStatus newStatus) {
        log.info("Updating room status for ID: {} to {}", roomId, newStatus);

        if (newStatus == null) {
            throw new InvalidDataException("Room status cannot be null");
        }

        Room room = getRoomOrThrow(roomId);
        RoomStatus currentStatus = room.getStatus();

        // Logic Nghiệp vụ: Kiểm tra sự chuyển đổi trạng thái hợp lệ
        // Ví dụ: Không thể chuyển từ BOOKED sang AVAILABLE (trừ khi hủy đặt qua booking
        // endpoint)
        if (currentStatus == RoomStatus.BOOKED && newStatus == RoomStatus.AVAILABLE) {
            log.warn("Invalid status transition from {} to {} for Room ID: {}", currentStatus, newStatus, roomId);
            throw new InvalidDataException(
                    "Cannot change room status from " + currentStatus + " to " + newStatus +
                            ". Use booking cancellation endpoint instead.");
        }

        // Cập nhật trạng thái
        room.setStatus(newStatus);
        room.setLastUpdated(LocalDate.now());
        roomRepository.save(room);

        log.info("Room ID {} status changed from {} to {}", roomId, currentStatus, newStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponseDTO> getRoomsByPartnerId(Integer partnerId) {
        log.info("Getting all rooms for partner ID: {}", partnerId);

        if (partnerId == null || partnerId <= 0) {
            throw new InvalidDataException("Partner ID must be greater than 0");
        }

        List<Room> rooms = roomRepository.findAllByPartner_Id(partnerId);

        return rooms.stream()
                .map(this::mapToDTO)
                .toList();
    }
}
