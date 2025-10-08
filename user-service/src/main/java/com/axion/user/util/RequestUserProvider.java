package com.axion.user.util;

import com.axion.common.enums.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

// Mostly AI Generated

@Component
public class RequestUserProvider {

    public UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new IllegalStateException("No authenticated user found");
        }
        return UUID.fromString(auth.getPrincipal().toString());
    }

    public UserRole getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().isEmpty()) {
            throw new IllegalStateException("No role found for current user");
        }
        // If there are multiple roles get first one
        String role = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        return UserRole.valueOf(role);
    }
}
