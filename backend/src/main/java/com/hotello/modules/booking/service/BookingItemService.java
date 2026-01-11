package com.hotello.modules.booking.service;

import com.hotello.modules.booking.dto.request.BookingItemRequest;
import com.hotello.modules.booking.dto.response.BookingItemResponse;

import java.util.List;

public interface BookingItemService {

    /**
     * Tạo booking item mới (thêm phòng vào đơn đặt)
     * Validate booking phải tồn tại trước khi tạo item
     * Tự động gán quantity = 1 nếu không cung cấp
     * 
     * @param request BookingItemRequest chứa thông tin (bookingId, roomId, checkIn,
     *                checkOut, quantity, price)
     * @return BookingItemResponse chứa thông tin item vừa tạo (bao gồm orderItemId)
     * @throws IllegalArgumentException nếu booking không tồn tại hoặc dữ liệu không
     *                                  hợp lệ
     */
    BookingItemResponse createBookingItem(BookingItemRequest request);

    /**
     * Lấy thông tin chi tiết của một booking item theo ID
     * 
     * @param bookingItemId ID của booking item cần lấy
     * @return BookingItemResponse chứa đầy đủ thông tin item
     * @throws IllegalArgumentException nếu không tìm thấy booking item
     */
    BookingItemResponse getBookingItemById(Integer bookingItemId);

    /**
     * Lấy danh sách booking items với các filter tùy chọn
     * Có thể filter theo bookingID (xem tất cả phòng trong 1 đơn)
     * Hoặc filter theo roomID (xem lịch sử đặt của 1 phòng)
     * Hoặc kết hợp cả 2 filter
     * 
     * @param bookingID ID của booking - optional (xem items của booking đó)
     * @param roomID    ID của phòng - optional (xem items chứa phòng đó)
     * @return List các BookingItemResponse thỏa mãn điều kiện
     */
    List<BookingItemResponse> getAllBookingItems(Integer bookingID, Integer roomID);

    /**
     * Cập nhật thông tin booking item (partial update)
     * Chỉ cập nhật các field không null trong request
     * Thường dùng để thay đổi ngày, số lượng, giá
     * 
     * @param bookingItemId ID của booking item cần update
     * @param request       BookingItemRequest chứa dữ liệu mới
     * @return BookingItemResponse với thông tin đã cập nhật
     * @throws IllegalArgumentException nếu không tìm thấy booking item
     */
    BookingItemResponse updateBookingItem(Integer bookingItemId, BookingItemRequest request);

    /**
     * Xóa booking item (xóa phòng khỏi đơn đặt)
     
     * @param bookingItemId ID của booking item cần xóa
     * @throws IllegalArgumentException nếu không tìm thấy booking item
     */
    void deleteBookingItem(Integer bookingItemId);
}
