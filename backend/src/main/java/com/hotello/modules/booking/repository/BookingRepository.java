package com.hotello.modules.booking.repository;

import com.hotello.modules.booking.model.Booking;
import com.hotello.common.constant.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository cho thao tác CRUD với bảng Booking
 * Cung cấp các phương thức tìm kiếm theo trạng thái, user, partner, ngày
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {

    /**
     * Tìm tất cả booking theo trạng thái
     * 
     * @param status Trạng thái booking (PENDING, CONFIRMED, CANCELLED, COMPLETED)
     * @return List các Booking có trạng thái tương ứng
     */
    List<Booking> findByStatus(BookingStatus status);

    /**
     * Tìm tất cả booking của một user
     * Dùng để hiển thị lịch sử đặt phòng của khách hàng
     * 
     * @param userId ID của user
     * @return List các Booking thuộc user đó
     */
    List<Booking> findByUser_Id(Integer userId);

    /**
     * Tìm tất cả booking của một partner (khách sạn)
     * CHÚ Ý: Method này chưa được sử dụng - có thể dùng cho:
     * - Partner dashboard xem tất cả booking của họ
     * - Admin xem booking theo từng khách sạn
     * - Report doanh thu theo partner
     * 
     * @param partnerId ID của partner (khách sạn)
     * @return List các Booking thuộc partner đó
     */
    List<Booking> findByPartner_Id(Integer partnerId);

    /**
     * Tìm booking trong khoảng thời gian
     * Dùng để filter booking theo ngày đặt (orderDate)
     * 
     * @param startDate Thời gian bắt đầu
     * @param endDate   Thời gian kết thúc
     * @return List các Booking có orderDate trong khoảng [startDate, endDate]
     */
    List<Booking> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Tìm booking theo cả trạng thái và userId
     * Kết hợp 2 điều kiện để filter chính xác hơn
     * Ví dụ: Tìm tất cả booking CONFIRMED của user ID=5
     * 
     * @param status Trạng thái booking
     * @param userId ID của user
     * @return List các Booking thỏa mãn cả 2 điều kiện
     */
    List<Booking> findByStatusAndUser_Id(BookingStatus status, Integer userId);

}
