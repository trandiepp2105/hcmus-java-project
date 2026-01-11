package com.hotello.modules.booking.service.impl;

import com.hotello.modules.booking.dto.request.BookingItemRequest;
import com.hotello.modules.booking.dto.response.BookingItemResponse;
import com.hotello.modules.booking.model.Booking;
import com.hotello.modules.booking.model.BookingItem;
import com.hotello.modules.booking.repository.BookingItemRepository;
import com.hotello.modules.booking.repository.BookingRepository;
import com.hotello.modules.booking.service.BookingItemService;
import com.hotello.modules.hotel.model.Room;
import com.hotello.modules.hotel.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service implementation cho quản lý booking items (chi tiết phòng trong
 * booking)
 * Mỗi booking có thể có nhiều booking items (nhiều phòng khác nhau)
 * Đã refactor theo hotel module pattern:
 * - Thêm @Slf4j cho logging
 * - Thêm helper methods: getBookingItemOrThrow(), mapToDTO()
 * - Sử dụng IllegalArgumentException
 * - Create/Update trả về BookingItemResponse
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BookingItemServiceImpl implements BookingItemService {

    private final BookingItemRepository bookingItemRepository;
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    /**
     * Helper method: Lấy booking item hoặc throw exception
     * 
     * @param bookingItemId ID của booking item
     * @return BookingItem entity
     * @throws IllegalArgumentException nếu không tìm thấy
     */

    private BookingItem getBookingItemOrThrow(Integer bookingItemId) {
        return bookingItemRepository.findById(bookingItemId)
                .orElseThrow(() -> new IllegalArgumentException("Booking item not found with ID: " + bookingItemId));
    }

    /**
     * Helper method: Chuyển Entity sang DTO
     * 
     * @param item BookingItem entity từ database
     * @return BookingItemResponse DTO cho client
     */
    private BookingItemResponse mapToDTO(BookingItem item) {
        return BookingItemResponse.builder()
                .orderItemId(item.getId())
                .roomId(item.getRoom().getId())
                .checkIn(item.getCheckIn())
                .checkOut(item.getCheckOut())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .build();
    }

    /**
     * Lấy danh sách booking items với các filter tùy chọn
     * Có thể lọc theo booking ID, room ID, hoặc kết hợp cả hai
     * 
     * @param bookingID ID của booking (để lấy tất cả items của booking đó)
     * @param roomID    ID của phòng (để lấy tất cả bookings của phòng đó)
     * @return List các BookingItemResponse
     */

    @Override
    public List<BookingItemResponse> getAllBookingItems(Integer bookingID, Integer roomID) {
        log.info("Fetching booking items with filters - BookingID: {}, RoomID: {}", bookingID, roomID);
        List<BookingItem> items;

        // Lọc theo điều kiện: kết hợp hoặc từng cái
        if (bookingID != null && roomID != null) {
            items = bookingItemRepository.findByBooking_IdAndRoom_Id(bookingID, roomID);
        } else if (bookingID != null) {
            items = bookingItemRepository.findByBooking_Id(bookingID);
        } else if (roomID != null) {
            items = bookingItemRepository.findByRoom_Id(roomID);
        } else {
            items = bookingItemRepository.findAll();
        }

        return items.stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * Lấy thông tin chi tiết của một booking item theo ID
     * 
     * @param bookingItemId ID của booking item cần lấy
     * @return BookingItemResponse chứa đầy đủ thông tin item
     * @throws IllegalArgumentException nếu không tìm thấy item
     */
    @Override
    public BookingItemResponse getBookingItemById(Integer bookingItemId) {
        log.info("Fetching booking item with ID: {}", bookingItemId);
        BookingItem item = getBookingItemOrThrow(bookingItemId);
        return mapToDTO(item);
    }

    /**
     * Tạo booking item mới (thêm phòng vào booking)
     * Validate booking phải tồn tại trước khi tạo item
     * 
     * @param request BookingItemRequest chứa thông tin phòng
     * @return BookingItemResponse với thông tin item vừa tạo
     * @throws IllegalArgumentException nếu booking không tồn tại
     */
    @Override
    @Transactional
    public BookingItemResponse createBookingItem(BookingItemRequest request) {
        log.info("Creating booking item for booking ID: {}", request.getBookingId());

        // Validate: Booking phải tồn tại
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Booking not found with ID: " + request.getBookingId()));

        // Validate: Room phải tồn tại
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Room not found with ID: " + request.getRoomId()));

        BookingItem item = new BookingItem();
        item.setBooking(booking);
        item.setRoom(room);
        item.setCheckIn(request.getCheckIn());
        item.setCheckOut(request.getCheckOut());
        item.setQuantity(request.getQuantity() != null ? request.getQuantity() : 1);
        item.setPrice(request.getPrice());

        BookingItem savedItem = bookingItemRepository.save(item);
        log.info("Booking item created successfully with ID: {}", savedItem.getId());
        return mapToDTO(savedItem);
    }

    /**
     * Cập nhật thông tin booking item
     * Chỉ cập nhật các field không null (partial update)
     * 
     * @param bookingItemId ID của booking item cần update
     * @param request       BookingItemRequest chứa thông tin mới
     * @return BookingItemResponse với thông tin đã cập nhật
     */
    @Override
    @Transactional
    public BookingItemResponse updateBookingItem(Integer bookingItemId, BookingItemRequest request) {
        log.info("Updating booking item with ID: {}", bookingItemId);
        BookingItem item = getBookingItemOrThrow(bookingItemId);

        // Partial update: chỉ update các field không null
        if (request.getRoomId() != null) {
            Room room = roomRepository.findById(request.getRoomId())
                    .orElseThrow(() -> new IllegalArgumentException("Room not found with ID: " + request.getRoomId()));
            item.setRoom(room);
        }
        if (request.getCheckIn() != null)
            item.setCheckIn(request.getCheckIn());
        if (request.getCheckOut() != null)
            item.setCheckOut(request.getCheckOut());
        if (request.getQuantity() != null)
            item.setQuantity(request.getQuantity());
        if (request.getPrice() != null)
            item.setPrice(request.getPrice());

        BookingItem updatedItem = bookingItemRepository.save(item);
        log.info("Booking item updated successfully with ID: {}", bookingItemId);
        return mapToDTO(updatedItem);
    }

    /**
     * Xóa booking item (xóa phòng khỏi booking)
     * 
     * @param bookingItemId ID của booking item cần xóa
     * @throws IllegalArgumentException nếu item không tồn tại
     */
    @Override
    @Transactional
    public void deleteBookingItem(Integer bookingItemId) {
        log.info("Deleting booking item with ID: {}", bookingItemId);
        // Validate trước khi xóa
        if (!bookingItemRepository.existsById(bookingItemId)) {
            throw new IllegalArgumentException("Booking item not found with ID: " + bookingItemId);
        }
        bookingItemRepository.deleteById(bookingItemId);
        log.info("Booking item deleted successfully with ID: {}", bookingItemId);
    }
}
