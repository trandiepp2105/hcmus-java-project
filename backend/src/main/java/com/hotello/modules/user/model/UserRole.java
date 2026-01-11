package com.hotello.modules.user.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "user_role")
@Getter
@Setter
public class UserRole {

    @EmbeddedId // Uses embedded primary key class
    private UserRoleId id;

    // @MapsId allows mapping parts of the composite key
    // to the Many-to-One relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId") // Map to the "userId" attribute in UserRoleId
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("roleId") // Map to the "roleId" attribute in UserRoleId
    @JoinColumn(name = "role_id")
    private Role role;

    @Column(name = "assigned_at")
    private LocalDate assignedAt;
}
