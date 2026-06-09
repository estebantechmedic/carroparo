package com.techmedic.crashcart.user.dto;

import com.techmedic.crashcart.user.UserRole;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

    private Long id;
    private String username;
    private String fullName;
    private String position;
    private UserRole role;
    private String roleDisplayName;
    private boolean enabled;
}
