package com.hotello.modules.booking.service.impl;

import com.hotello.modules.booking.dto.request.HistoryRequest;
import com.hotello.modules.booking.dto.response.HistoryResponse;
import com.hotello.modules.booking.model.Booking;
import com.hotello.modules.booking.model.History;
import com.hotello.modules.booking.repository.BookingRepository;
import com.hotello.modules.booking.repository.HistoryRepository;
import com.hotello.modules.booking.service.HistoryService;
import com.hotello.common.constant.HistoryAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service implementation cho quản lý lịch sử booking
 * Lưu trữ tất cả các thay đổi/hành động trên booking để audit
 * Ví dụ: Created, Updated, Cancelled, Confirmed, etc.
 * Đã refactor theo hotel module pattern:
 * - Thêm @Slf4j cho logging
 * - Thêm helper methods: getHistoryOrThrow(), mapToDTO()
 * - Sử dụng IllegalArgumentException
 * - Create/Update trả về HistoryResponse
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HistoryServiceImpl implements HistoryService {

    private final HistoryRepository historyRepository;
    private final BookingRepository bookingRepository;

    /**
     * Helper method: Lấy history hoặc throw exception
     * 
     * @param historyId ID của history record
     * @return History entity
     * @throws IllegalArgumentException nếu không tìm thấy
     */
    private History getHistoryOrThrow(Integer historyId) {
        return historyRepository.findById(historyId)
                .orElseThrow(() -> new IllegalArgumentException("History not found with ID: " + historyId));
    }

    /**
     * Helper method: Chuyển Entity sang DTO
     * 
     * @param history History entity từ database
     * @return HistoryResponse DTO cho client
     */
    private HistoryResponse mapToDTO(History history) {
        return HistoryResponse.builder()
                .historyId(history.getId())
                .bookingId(history.getBooking().getId())
                .action(history.getAction())
                .status(history.getStatus())
                .note(history.getNote())
                .createdAt(history.getCreatedAt())
                .build();
    }

    /**
     * Lấy danh sách lịch sử với các filter tùy chọn
     * Nếu filter theo bookingId, sẽ sắp xếp theo createdAt giảm dần (mới nhất
     * trước)
     * 
     * @param bookingId ID của booking (để xem lịch sử của booking đó)
     * @param action    Loại hành động (Created, Updated, Cancelled, etc.)
     * @param date      Ngày thực hiện hành động
     * @return List các HistoryResponse
     */
    @Override
    public List<HistoryResponse> getAllHistory(Integer bookingId, HistoryAction action, LocalDate date) {
        log.info("Fetching history with filters - BookingID: {}, Action: {}, Date: {}", bookingId, action, date);
        List<History> histories;

        // Lọc theo điều kiện
        if (bookingId != null) {
            histories = historyRepository.findByBooking_IdOrderByCreatedAtDesc(bookingId);
        } else if (action != null) {
            histories = historyRepository.findByAction(action);
        } else if (date != null) {
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(23, 59, 59);
            histories = historyRepository.findByCreatedAtBetween(startOfDay, endOfDay);
        } else {
            histories = historyRepository.findAll();
        }

        return histories.stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * Lấy thông tin chi tiết của một history record theo ID
     * 
     * @param historyId ID của history record
     * @return HistoryResponse chứa đầy đủ thông tin
     * @throws IllegalArgumentException nếu không tìm thấy history
     */
    @Override
    public HistoryResponse getHistoryById(Integer historyId) {
        log.info("Fetching history with ID: {}", historyId);
        History history = getHistoryOrThrow(historyId);
        return mapToDTO(history);
    }

    /**
     * Tạo history record mới cho booking
     * Dùng để tracking các thay đổi: Created, Updated, Cancelled, etc.
     * 
     * @param request HistoryRequest chứa action và note
     * @return HistoryResponse với thông tin history vừa tạo
     * @throws IllegalArgumentException nếu booking không tồn tại
     */
    @Override
    @Transactional
    public HistoryResponse createHistory(HistoryRequest request) {
        log.info("Creating history for booking ID: {}", request.getBookingId());

        // Validate: Booking phải tồn tại
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Booking not found with ID: " + request.getBookingId()));

        History history = new History();
        history.setBooking(booking);
        history.setAction(request.getAction());
        history.setStatus(request.getStatus() != null ? request.getStatus() : booking.getStatus());
        history.setNote(request.getNote());
        history.setCreatedAt(request.getCreatedAt() != null ? request.getCreatedAt() : LocalDateTime.now());

        History savedHistory = historyRepository.save(history);
        log.info("History created successfully with ID: {}", savedHistory.getId());
        return mapToDTO(savedHistory);
    }

    /**
     * Cập nhật history record
     * Chỉ cho phép cập nhật note (không cho sửa action và createdAt)
     * 
     * @param historyId ID của history record cần update
     * @param request   HistoryRequest chứa note mới
     * @return HistoryResponse với thông tin đã cập nhật
     */
    @Override
    @Transactional
    public HistoryResponse updateHistory(Integer historyId, HistoryRequest request) {
        log.info("Updating history with ID: {}", historyId);
        History history = getHistoryOrThrow(historyId);

        // Cho phép update note và status, không sửa action và timestamp
        if (request.getNote() != null) {
            history.setNote(request.getNote());
        }
        if (request.getStatus() != null) {
            history.setStatus(request.getStatus());
        }

        History updatedHistory = historyRepository.save(history);
        log.info("History updated successfully with ID: {}", historyId);
        return mapToDTO(updatedHistory);
    }

    /**
     * Xóa history record
     * Lưu ý: Trong thực tế thường không xóa history vì cần giữ để audit
     * 
     * @param historyId ID của history record cần xóa
     * @throws IllegalArgumentException nếu history không tồn tại
     */
    @Override
    @Transactional
    public void deleteHistory(Integer historyId) {
        log.info("Deleting history with ID: {}", historyId);
        // Validate trước khi xóa
        if (!historyRepository.existsById(historyId)) {
            throw new IllegalArgumentException("History not found with ID: " + historyId);
        }
        historyRepository.deleteById(historyId);
        log.info("History deleted successfully with ID: {}", historyId);
    }
}
