package com.hotello.modules.hotel.service;

import com.hotello.common.dto.response.PageResponse;
import com.hotello.modules.hotel.dto.request.RoomRequestDTO;
import com.hotello.modules.hotel.dto.response.RoomResponseDTO;
import com.hotello.modules.hotel.util.RoomStatus;

import java.util.List;

public interface RoomService {

    // POST /api/v1/hotels/rooms
    Integer createRoom(RoomRequestDTO request);

    // GET /api/v1/hotels/rooms/{id}
    RoomResponseDTO getRoomById(Integer roomId);

    // GET /api/v1/hotels/rooms?floor=x&number=y (Tìm kiếm/Lọc)
    PageResponse<List<RoomResponseDTO>> getAllRooms(Integer roomFloor, String roomNumber, int pageNo, int pageSize);

    // PUT /api/v1/hotels/rooms/{id}
    void updateRoom(Integer roomId, RoomRequestDTO request);

    // DELETE /api/v1/hotels/rooms/{id}
    void deleteRoom(Integer roomId);

    void updateRoomStatus(Integer roomId, RoomStatus newStatus);

    // GET /api/v1/partners/{partnerId}/rooms
    List<RoomResponseDTO> getRoomsByPartnerId(Integer partnerId);
}