package com.hotello.modules.booking.model;

import com.hotello.common.constant.HistoryAction;
import com.hotello.common.constant.BookingStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity đại diện cho bảng history trong database
 * Lưu trữ lịch sử thay đổi của các booking
 * Dùng để tracking và audit các actions trên booking
 */
@Entity
@Table(name = "history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class History {

    // ID tự động tăng của history
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Quan hệ Many-to-One với Booking (nhiều history records thuộc 1 booking)
    // LAZY loading: chỉ load khi cần thiết để tối ưu performance
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    // Hành động được thực hiện: Created, Updated, Cancelled, Confirmed, etc (không
    // được null)
    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 50)
    private HistoryAction action;

    // Trạng thái sau khi thực hiện action: Pending, Confirmed, Cancelled, Completed
    // (không được null)
    // Dùng để track trạng thái booking sau mỗi thay đổi
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BookingStatus status;

    // Ghi chú chi tiết về hành động (có thể null)
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    // Thời gian thực hiện action (không được null)
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
