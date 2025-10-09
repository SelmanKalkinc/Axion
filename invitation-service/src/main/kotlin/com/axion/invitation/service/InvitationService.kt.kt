package com.axion.invitation.service

import com.axion.common.enums.UserRole
import com.axion.invitation.model.Invitation
import com.axion.invitation.model.InvitationStatus
import com.axion.invitation.repository.InvitationRepository
import com.axion.invitation.util.RequestUserProvider
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class InvitationService(
    private val repository: InvitationRepository,
    private val requestUserProvider: RequestUserProvider,
    private val kafkaTemplate: KafkaTemplate<String, String>,
    private val emailService: EmailService,

    // System user ID for automated tasks
    internal val SYSTEM_USER_ID: UUID = UUID.fromString("00000000-0000-0000-0000-000000000000")
) {

    @Transactional
    fun createInvitation(userId: UUID, organizationId: UUID, message: String?): Invitation {
        val currentUserId = requestUserProvider.getCurrentUserId()
        val role = requestUserProvider.getCurrentUserRole()

        // Role check
        if (role != UserRole.ADMIN && role != UserRole.MANAGER) {
            throw SecurityException("Only ADMIN or MANAGER can create invitations")
        }

        // Pending invitation check
        val existingPending = repository.findByUserIdAndOrganizationIdAndStatus(
            userId, organizationId, InvitationStatus.PENDING
        )
        if (existingPending != null) throw IllegalArgumentException("Pending invitation already exists")

        // Rejected invitation check
        val lastInvitation = repository.findTopByUserIdAndOrganizationIdOrderByCreatedAtDesc(userId, organizationId)
        if (lastInvitation != null && lastInvitation.status == InvitationStatus.REJECTED) {
            throw IllegalArgumentException("Cannot reinvite user because the last invitation was rejected")
        }

        val invitation = Invitation(
            userId = userId,
            organizationId = organizationId,
            invitationMessage = message,
            createdBy = currentUserId,
            updatedBy = currentUserId
        )

        val savedInvitation = repository.save(invitation)

        // Email sending (mocked)
        emailService.sendEmail(
            to = "user-$userId@example.com",
            subject = "You have a new invitation!",
            body = "You have been invited to organization $organizationId. Message: $message"
        )

        return savedInvitation
    }

    fun acceptInvitation(invitationId: UUID): Invitation {
        val invitation = repository.findById(invitationId).orElseThrow()
        val currentUserId = requestUserProvider.getCurrentUserId()

        if (invitation.userId != currentUserId) {
            throw SecurityException("You can only accept your own invitations")
        }

        invitation.status = InvitationStatus.ACCEPTED
        invitation.updatedAt = LocalDateTime.now()
        invitation.updatedBy = currentUserId
        val saved = repository.save(invitation)

        // Publish to Kafka topic
        val message = """{"userId":"${invitation.userId}","organizationId":"${invitation.organizationId}"}"""
        kafkaTemplate.send("invitation-accepted", message)

        return saved
    }


    fun rejectInvitation(invitationId: UUID): Invitation {
        val invitation = repository.findById(invitationId).orElseThrow()
        val currentUserId = requestUserProvider.getCurrentUserId()

        if (invitation.userId != currentUserId) {
            throw SecurityException("You can only reject your own invitations")
        }
        invitation.status = InvitationStatus.REJECTED
        invitation.updatedAt = LocalDateTime.now()
        invitation.updatedBy = requestUserProvider.getCurrentUserId()
        return repository.save(invitation)
    }

    // Daily job to expire old invitations
    @Scheduled(cron = "0 0 0 * * ?") // Daily at 00:00
    fun expireInvitations() {
        val pendingInvitations = repository.findAllByStatus(InvitationStatus.PENDING)
        val now = LocalDateTime.now()
        pendingInvitations.forEach {
            if (it.createdAt.plusDays(7).isBefore(now)) {
                it.status = InvitationStatus.EXPIRED
                it.updatedAt = now
                it.updatedBy = SYSTEM_USER_ID
                repository.save(it)
            }
        }
    }
}
