package com.hotello.modules.hotel.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "room_image", indexes = {
        @Index(name = "idx_image_room", columnList = "room_id"),
        @Index(name = "idx_image_primary", columnList = "room_id,is_primary")
})
public class RoomImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room; // FK: RoomID - BẮT BUỘC

    @Column(name = "image_url", nullable = false, length = 1000)
    private String imageUrl;

    @Builder.Default
    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary = false;

    @Column(name = "image_caption", length = 100)
    private String imageCaption;

    @Column(name = "image_type", length = 10)
    private String imageType;

    @Builder.Default
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 1;

    @Column(name = "upload_date", nullable = false)
    private LocalDate uploadDate;
}