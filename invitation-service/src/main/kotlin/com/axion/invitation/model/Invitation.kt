package com.axion.invitation.model

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

// AI generated

@Entity
@Table(
    name = "invitation",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_user_org_status",
            columnNames = ["user_id", "organization_id", "status"]
        )
    ],
    indexes = [
        Index(name = "idx_user_org_status", columnList = "user_id, organization_id, status")
    ]
)
data class Invitation(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "user_id", nullable = false)
    val userId: UUID,

    @Column(name = "organization_id", nullable = false)
    val organizationId: UUID,

    @Column(name = "invitation_message")
    val invitationMessage: String?,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: InvitationStatus = InvitationStatus.PENDING,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    val createdBy: UUID,

    @Column(nullable = false)
    var updatedBy: UUID
)

enum class InvitationStatus {
    PENDING, ACCEPTED, REJECTED, EXPIRED
}
