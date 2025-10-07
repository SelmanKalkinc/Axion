package com.axion.invitation.model

import com.axion.common.enums.UserRole
import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

@Entity
data class Invitation(
    @Id
    val id: UUID = UUID.randomUUID(),
    val userId: UUID,
    val organizationId: UUID,
    val invitationMessage: String?,
    @Enumerated(EnumType.STRING)
    var status: InvitationStatus = InvitationStatus.PENDING,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now(),
    val createdBy: UUID,
    var updatedBy: UUID
)

enum class InvitationStatus {
    PENDING, ACCEPTED, REJECTED, EXPIRED
}
