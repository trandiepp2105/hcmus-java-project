package com.hotello.modules.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoleCreateRequest {
    @NotBlank(message = "Role name cannot be blank")
    private String roleName;
    private String description;
}
