package com.axion.invitation.repository

import com.axion.invitation.model.Invitation
import com.axion.invitation.model.InvitationStatus
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface InvitationRepository : JpaRepository<Invitation, UUID> {

    fun findByUserIdAndOrganizationIdAndStatus(userId: UUID, organizationId: UUID, status: InvitationStatus): Invitation?

    fun findAllByStatus(status: InvitationStatus): List<Invitation>

    fun findTopByUserIdAndOrganizationIdOrderByCreatedAtDesc(userId: UUID, organizationId: UUID): Invitation?

}
