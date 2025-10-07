package com.axion.invitation.service

import com.axion.common.enums.UserRole
import com.axion.invitation.model.Invitation
import com.axion.invitation.model.InvitationStatus
import com.axion.invitation.repository.InvitationRepository
import com.axion.invitation.util.RequestUserProvider
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.util.*

@Service
class InvitationService(
    private val repository: InvitationRepository,
    private val requestUserProvider: RequestUserProvider
) {

    fun createInvitation(userId: UUID, organizationId: UUID, message: String?): Invitation {
        val currentUserId = requestUserProvider.getCurrentUserId()
        val role = requestUserProvider.getCurrentUserRole()

        // Role kontrolü
        if (role != UserRole.ADMIN && role != UserRole.MANAGER) {
            throw SecurityException("Only ADMIN or MANAGER can create invitations")
        }

        // Pending invitation check
        val existingPending = repository.findByUserIdAndOrganizationIdAndStatus(
            userId, organizationId, InvitationStatus.PENDING
        )
        if (existingPending != null) throw IllegalArgumentException("Pending invitation already exists")

        // Son invitation kontrolü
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

        return repository.save(invitation)
    }

    fun acceptInvitation(invitationId: UUID): Invitation {
        val invitation = repository.findById(invitationId).orElseThrow()
        val currentUserId = requestUserProvider.getCurrentUserId()

        // Kullanıcı sadece kendi davetini onaylayabilir
        if (invitation.userId != currentUserId) {
            throw SecurityException("You can only accept your own invitations")
        }

        invitation.status = InvitationStatus.ACCEPTED
        invitation.updatedAt = LocalDateTime.now()
        invitation.updatedBy = currentUserId
        return repository.save(invitation)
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

    // Günlük EXPIRED job
    @Scheduled(cron = "0 0 0 * * ?") // Her gün 00:00
    fun expireInvitations() {
        val pendingInvitations = repository.findAllByStatus(InvitationStatus.PENDING)
        val now = LocalDateTime.now()
        pendingInvitations.forEach {
            if (it.createdAt.plusDays(7).isBefore(now)) {
                it.status = InvitationStatus.EXPIRED
                it.updatedAt = now
                it.updatedBy = requestUserProvider.getCurrentUserId()
                repository.save(it)
            }
        }
    }
}
