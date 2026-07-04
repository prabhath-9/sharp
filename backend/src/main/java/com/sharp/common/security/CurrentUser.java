package com.sharp.common.security;

import org.springframework.security.core.context.SecurityContextHolder;

/** Convenience accessor for the authenticated principal's user id. */
public final class CurrentUser {

    private CurrentUser() {}

    public static Long id() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails principal) {
            return principal.getId();
        }
        return null;
    }
}
