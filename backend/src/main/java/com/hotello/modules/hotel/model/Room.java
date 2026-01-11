package com.hotello.modules.hotel.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.Set;
import com.hotello.modules.hotel.util.RoomStatus;
import com.hotello.modules.partner.model.Partner;

/**
 * Phòng cụ thể: Mỗi phòng thuộc một loại phòng và một khách sạn
 * Ví dụ: Khách sạn A có 10 phòng VIP
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "room", indexes = {
        @Index(name = "idx_room_partner", columnList = "partner_id"),
        @Index(name = "idx_room_type", columnList = "room_type_id"),
        @Index(name = "idx_room_status", columnList = "status"),
        @Index(name = "idx_room_partner_status", columnList = "partner_id,status"),
        @Index(name = "idx_room_type_status", columnList = "room_type_id,status")
})
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "room_number", nullable = false, length = 10)
    private String roomNumber;

    // FK tới Partner (Khách sạn) - BẮT BUỘC
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;

    // FK tới RoomType (Loại phòng) - BẮT BUỘC
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;

    @Column(name = "room_description", length = 500)
    private String roomDescription;

    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;

    @Column(name = "last_updated", nullable = false)
    private LocalDate lastUpdated;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RoomStatus status = RoomStatus.AVAILABLE;

    // 1:N với RoomImage
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<RoomImage> images;
}
