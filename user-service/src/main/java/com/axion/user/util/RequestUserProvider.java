package com.axion.user.util;

import com.axion.common.enums.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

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
        // Eğer birden fazla rol varsa sadece ilkini alıyoruz
        String role = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        return UserRole.valueOf(role);
    }
}
