package com.hotello.modules.user.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RoleAssignmentRequest {
    @NotNull(message = "Role ID cannot be null")
    private Integer roleId;
}
