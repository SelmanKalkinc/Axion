package com.axion.invitation.util

import com.axion.common.enums.UserRole
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import java.util.*

// Mostly AI Generated

@Component
class RequestUserProvider {

    fun getCurrentUserId(): UUID {
        val principal = SecurityContextHolder.getContext().authentication.principal
        return UUID.fromString(principal.toString())
    }

    fun getCurrentUserRole(): UserRole {
        val role = SecurityContextHolder.getContext().authentication.authorities
            .firstOrNull()?.authority ?: throw IllegalStateException("Role not found")
        return UserRole.valueOf(role.replace("ROLE_", ""))
    }
}
