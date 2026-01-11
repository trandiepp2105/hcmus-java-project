package com.hotello.modules.partner.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

/**
 * Partner entity representing a hotel/accommodation partner
 * Address information is stored directly in this entity using Goong.io API data
 */
@Entity
@Table(name = "partner")
@Getter
@Setter
public class Partner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "partner_name", length = 255, nullable = false)
    private String partnerName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "contact_email", length = 255, unique = true, nullable = false)
    private String contactEmail;

    @Column(name = "contact_phone", length = 20, nullable = false)
    private String contactPhone;

    @Column(name = "status", length = 50, nullable = false)
    private String status;

    @Column(name = "created_at")
    private LocalDate createdAt;

    // ==================== Address Fields (from Goong.io API) ====================

    /**
     * Full formatted address from Goong.io
     * Example: "123 Nguyễn Huệ, Phường Bến Nghé, Quận 1, Thành phố Hồ Chí Minh"
     */
    @Column(name = "full_address", length = 500)
    private String fullAddress;

    /**
     * Goong.io place ID for reference
     */
    @Column(name = "place_id", length = 500)
    private String placeId;

    /**
     * Latitude coordinate
     */
    @Column(name = "latitude")
    private Double latitude;

    /**
     * Longitude coordinate
     */
    @Column(name = "longitude")
    private Double longitude;

    /**
     * Province/City name
     * Example: "Thành phố Hồ Chí Minh", "Hà Nội"
     */
    @Column(name = "province", length = 100)
    private String province;

    /**
     * District name
     * Example: "Quận 1", "Quận Hoàn Kiếm"
     */
    @Column(name = "district", length = 100)
    private String district;

    /**
     * Ward/Commune name
     * Example: "Phường Bến Nghé", "Phường Tràng Tiền"
     */
    @Column(name = "ward", length = 100)
    private String ward;

    // Note: Partner-Staff relationship is managed via partner_staff junction table
    // See PartnerStaff entity for staff management
}
