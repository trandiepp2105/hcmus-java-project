package com.hotello.modules.hotel.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.Set;
import com.hotello.modules.partner.model.Partner;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "room_type")
public class RoomType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "type_name", nullable = false, length = 200)
    private String typeName;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "base_capacity", nullable = false)
    private Integer baseCapacity;

    @Column(name = "max_capacity", nullable = false)
    private Integer maxCapacity;

    // Pricing fields
    @Column(name = "base_price", precision = 15, scale = 2, nullable = false)
    private BigDecimal basePrice;

    @Column(name = "price", precision = 15, scale = 2, nullable = false)
    private BigDecimal price;

    // N:1 với Partner (each room type belongs to one partner)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;

    // 1:N với Room
    @OneToMany(mappedBy = "roomType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Room> rooms;
}
