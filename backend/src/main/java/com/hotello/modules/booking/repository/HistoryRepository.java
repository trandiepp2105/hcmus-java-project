package com.hotello.modules.booking.repository;

import com.hotello.modules.booking.model.History;
import com.hotello.common.constant.HistoryAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HistoryRepository extends JpaRepository<History, Integer> {

    /**
     * Tìm tất cả lịch sử của một booking
     * CHÚ Ý: Method này KHÔNG ĐƯỢC DÙNG - sử dụng
     * findByBooking_IdOrderByCreatedAtDesc thay thế
     * 
     * @param bookingId ID của booking
     * @return List các History thuộc booking đó (không sắp xếp)
     * @deprecated Sử dụng {@link #findByBooking_IdOrderByCreatedAtDesc(Integer)} để
     *             có kết quả được sắp xếp
     */
    @Deprecated
    List<History> findByBooking_Id(Integer bookingId);

    /**
     * Tìm tất cả lịch sử theo loại hành động
     * Ví dụ: Tìm tất cả các lần CANCELLED hoặc CONFIRMED
     * 
     * @param action Loại hành động (CREATED, UPDATED, CONFIRMED, CANCELLED, etc.)
     * @return List các History có action tương ứng
     */
    List<History> findByAction(HistoryAction action);

    /**
     * Tìm lịch sử trong khoảng thời gian
     * Dùng để xem các thay đổi đã xảy ra trong một khoảng thời gian cụ thể
     * 
     * @param startDate Thời gian bắt đầu
     * @param endDate   Thời gian kết thúc
     * @return List các History có createdAt trong khoảng [startDate, endDate]
     */
    List<History> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Tìm tất cả lịch sử của một booking, sắp xếp theo thời gian giảm dần
     * Method này được ưu tiên sử dụng vì trả về kết quả đã sắp xếp (mới nhất trước)
     * 
     * @param bookingId ID của booking
     * @return List các History thuộc booking đó, sắp xếp theo createdAt DESC
     */
    List<History> findByBooking_IdOrderByCreatedAtDesc(Integer bookingId);
}
