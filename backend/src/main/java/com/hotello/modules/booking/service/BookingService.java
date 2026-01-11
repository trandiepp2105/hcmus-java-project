package com.hotello.modules.booking.service;

import com.hotello.modules.booking.dto.request.BookingRequest;
import com.hotello.modules.booking.dto.request.PriceCalculationRequest;
import com.hotello.modules.booking.dto.response.BookingResponse;
import com.hotello.modules.booking.dto.response.PriceCalculationResponse;
import com.hotello.common.constant.BookingStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface cho quản lý Booking
 * Định nghĩa các phương thức CRUD và logic nghiệp vụ cho booking
 */
public interface BookingService {

    /**
     * Tạo booking mới (tạo đơn đặt phòng)
     * Tự động gán orderDate = now và status = "Pending" nếu không cung cấp
     * 
     * @param request BookingRequest chứa thông tin booking (userId, partnerId,
     *                paymentId, items, etc.)
     * @return BookingResponse chứa thông tin booking vừa tạo (bao gồm bookingId tự
     *         động sinh)
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ
     */
    BookingResponse createBooking(BookingRequest request);

    /**
     * Lấy thông tin chi tiết của một booking theo ID
     * 
     * @param bookingId ID của booking cần lấy
     * @return BookingResponse chứa đầy đủ thông tin booking
     * @throws IllegalArgumentException nếu không tìm thấy booking với ID này
     */
    BookingResponse getBookingById(Integer bookingId);

    /**
     * Lấy danh sách tất cả bookings với các filter tùy chọn
     * Nếu không truyền filter nào (tất cả null) sẽ trả về toàn bộ bookings
     * Có thể kết hợp nhiều filter: ví dụ status="Confirmed" và userID=5
     * 
     * @param status Trạng thái booking (Pending, Confirmed, Cancelled, Completed) -
     *               optional
     * @param userID ID của user để xem bookings của user đó - optional
     * @param date   Ngày đặt phòng (orderDate) - optional
     * @return List các BookingResponse thỏa mãn điều kiện filter
     */
    List<BookingResponse> getAllBookings(BookingStatus status, Integer userID, LocalDate date);

    /**
     * Cập nhật thông tin booking (partial update)
     * Chỉ cập nhật các field không null trong request
     * Các field null sẽ giữ nguyên giá trị cũ
     * 
     * @param bookingId ID của booking cần update
     * @param request   BookingRequest chứa dữ liệu mới (các field null sẽ không
     *                  đổi)
     * @return BookingResponse với thông tin đã cập nhật
     * @throws IllegalArgumentException nếu không tìm thấy booking
     */
    BookingResponse updateBooking(Integer bookingId, BookingRequest request);

    /**
     * Xóa booking khỏi hệ thống
     * CHÚ Ý: Trong thực tế nên cân nhắc update status="Cancelled" thay vì xóa hoàn
     * toàn
     * 
     * @param bookingId ID của booking cần xóa
     * @throws IllegalArgumentException nếu không tìm thấy booking
     */
    void deleteBooking(Integer bookingId);

    /**
     * Tính toán tổng giá tiền booking (bao gồm thuế, phí, dịch vụ thêm)
     * 
     * @param request PriceCalculationRequest chứa basePrice và các lựa chọn dịch vụ
     * @return PriceCalculationResponse chứa chi tiết các khoản tiền
     */
    PriceCalculationResponse calculatePrice(PriceCalculationRequest request);
}
