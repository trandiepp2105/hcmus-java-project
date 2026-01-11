package com.hotello.modules.booking.service;

import com.hotello.modules.booking.dto.request.HistoryRequest;
import com.hotello.modules.booking.dto.response.HistoryResponse;
import com.hotello.common.constant.HistoryAction;

import java.time.LocalDate;
import java.util.List;

public interface HistoryService {

    /**
     * Tạo bản ghi lịch sử mới cho booking
     * Dùng để tracking các hành động: Created, Updated, Cancelled, Confirmed, etc.
     * Tự động gán createdAt = now nếu không cung cấp
     * Validate booking phải tồn tại trước khi tạo history
     * 
     * @param request HistoryRequest chứa thông tin (bookingId, action, note)
     * @return HistoryResponse chứa thông tin lịch sử vừa tạo (bao gồm historyId)
     * @throws IllegalArgumentException nếu booking không tồn tại
     */
    HistoryResponse createHistory(HistoryRequest request);

    /**
     * Lấy thông tin chi tiết của một bản ghi lịch sử theo ID
     * 
     * @param historyId ID của lịch sử cần lấy
     * @return HistoryResponse chứa đầy đủ thông tin
     * @throws IllegalArgumentException nếu không tìm thấy history
     */
    HistoryResponse getHistoryById(Integer historyId);

    /**
     * Lấy danh sách lịch sử với các filter tùy chọn
     * Nếu filter theo bookingId, kết quả sẽ được sắp xếp theo createdAt DESC (mới
     * nhất trước)
     
     * @param bookingId ID của booking - optional (xem lịch sử của booking đó)
     * @param action    Loại hành động - optional (CREATED, UPDATED, CANCELLED,
     *                  etc.)
     * @param date      Ngày tạo lịch sử - optional (xem thay đổi trong ngày đó)
     * @return List các HistoryResponse thỏa mãn điều kiện, sắp xếp theo thời gian
     */
    List<HistoryResponse> getAllHistory(Integer bookingId, HistoryAction action, LocalDate date);

    /**
     * Cập nhật bản ghi lịch sử
     * CHÚ Ý: Chỉ cho phép cập nhật note, KHÔNG sửa action và createdAt
     * Vì lịch sử cần giữ nguyên tính toàn vẹn (audit log)
     * 
     * @param historyId ID của lịch sử cần update
     * @param request   HistoryRequest chứa note mới (các field khác bị bỏ qua)
     * @return HistoryResponse với thông tin đã cập nhật
     * @throws IllegalArgumentException nếu không tìm thấy history
     */
    HistoryResponse updateHistory(Integer historyId, HistoryRequest request);

    /**
     * Xóa bản ghi lịch sử
     * CHÚ Ý: Trong production KHÔNG NÊN xóa lịch sử vì cần giữ để audit
     * Chỉ dùng cho testing/development
     * 
     * @param historyId ID của lịch sử cần xóa
     * @throws IllegalArgumentException nếu không tìm thấy history
     */
    void deleteHistory(Integer historyId);
}
