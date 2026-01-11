package com.hotello.modules.user.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {
    private Integer userId;
    private String name;
    private String email;
    private String phoneNumber;
    private String avatarUrl;
    private Boolean verified;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
