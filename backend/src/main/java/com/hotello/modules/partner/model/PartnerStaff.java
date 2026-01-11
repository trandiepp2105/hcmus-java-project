package com.hotello.modules.partner.model;

import com.hotello.modules.user.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Entity representing the relationship between Partner (hotel) and User (staff)
 * Uses composite primary key (partner_id, user_id)
 */
@Entity
@Table(name = "partner_staff")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PartnerStaff {

    @EmbeddedId
    private PartnerStaffId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("partnerId")
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "position", length = 100)
    private String position;

    @Column(name = "joined_at")
    private LocalDate joinedAt;

    /**
     * Composite Primary Key class
     */
    @Embeddable
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PartnerStaffId implements Serializable {

        @Column(name = "partner_id")
        private Integer partnerId;

        @Column(name = "user_id")
        private Integer userId;

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o == null || getClass() != o.getClass())
                return false;
            PartnerStaffId that = (PartnerStaffId) o;
            return partnerId.equals(that.partnerId) && userId.equals(that.userId);
        }

        @Override
        public int hashCode() {
            return 31 * partnerId.hashCode() + userId.hashCode();
        }
    }
}
