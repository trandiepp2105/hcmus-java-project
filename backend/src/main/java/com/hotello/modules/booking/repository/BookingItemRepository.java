package com.hotello.modules.booking.repository;

import com.hotello.modules.booking.model.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingItemRepository extends JpaRepository<BookingItem, Integer> {

    /**
     * Tìm tất cả booking items của một booking cụ thể
     * 
     * @param bookingId ID của booking
     * @return List các BookingItem thuộc booking đó
     */
    List<BookingItem> findByBooking_Id(Integer bookingId);

    /**
     * Tìm tất cả booking items cho một phòng cụ thể
     * Dùng để xem lịch sử đặt phòng của một room
     * 
     * @param roomId ID của phòng
     * @return List các BookingItem có chứa phòng đó
     */
    List<BookingItem> findByRoom_Id(Integer roomId);

    /**
     * Tìm booking items có ngày check-in trong khoảng thời gian
     * CHÚ Ý: Method này chưa được sử dụng - có thể dùng cho tính năng:
     * - Report phòng được đặt trong tháng/quý
     * - Dashboard thống kê check-in
     * - Tìm booking theo khoảng thời gian
     * 
     * @param startDate Ngày bắt đầu
     * @param endDate   Ngày kết thúc
     * @return List các BookingItem có check-in trong khoảng [startDate, endDate]
     */
    List<BookingItem> findByCheckInBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Tìm booking item cụ thể theo cả bookingId và roomId
     * Dùng khi cần kiểm tra một phòng cụ thể trong một booking cụ thể
     * 
     * @param bookingId ID của booking
     * @param roomId    ID của phòng
     * @return List các BookingItem thỏa mãn cả 2 điều kiện
     */
    List<BookingItem> findByBooking_IdAndRoom_Id(Integer bookingId, Integer roomId);
}
