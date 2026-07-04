package com.sharp.modules.auth.dto;

import com.sharp.common.security.CustomUserDetails;
import java.util.Set;

public record UserSummary(
        Long id,
        String username,
        String email,
        String fullName,
        Set<String> roles
) {
    public static UserSummary from(CustomUserDetails user) {
        return new UserSummary(user.getId(), user.getUsername(), user.getEmail(),
                user.getFullName(), user.getRoleNames());
    }
}
