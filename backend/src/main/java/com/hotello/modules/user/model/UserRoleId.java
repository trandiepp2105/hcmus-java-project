package com.hotello.modules.user.model;

import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

@Embeddable // Mark this as an embeddable layer for composite key
@Getter
@Setter
@EqualsAndHashCode // Very important for composite primary keys
public class UserRoleId implements Serializable {
    private Integer userId;
    private Integer roleId;
}
