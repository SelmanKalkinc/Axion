package com.axion.invitation.service

import com.axion.common.enums.UserRole
import com.axion.invitation.model.Invitation
import com.axion.invitation.model.InvitationStatus
import com.axion.invitation.repository.InvitationRepository
import com.axion.invitation.util.RequestUserProvider
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyString
import org.mockito.ArgumentMatchers.eq
import org.mockito.Mockito.*
import org.springframework.kafka.core.KafkaTemplate
import java.time.LocalDateTime
import java.util.*
import kotlin.test.assertFailsWith

// Mostly AI generated

class InvitationServiceTest {

    private lateinit var repository: InvitationRepository
    private lateinit var requestUserProvider: RequestUserProvider
    private lateinit var kafkaTemplate: KafkaTemplate<String, String>
    private lateinit var emailService: EmailService // YENİ EKLENDİ
    private lateinit var service: InvitationService

    private val currentUserId = UUID.randomUUID()
    private val userId = UUID.randomUUID()
    private val organizationId = UUID.randomUUID()

    @BeforeEach
    fun setup() {
        repository = mock(InvitationRepository::class.java)
        requestUserProvider = mock(RequestUserProvider::class.java)
        kafkaTemplate = mock(KafkaTemplate::class.java) as KafkaTemplate<String, String>
        emailService = mock(EmailService::class.java) // YENİ MOCK EKLENDİ

        `when`(requestUserProvider.getCurrentUserId()).thenReturn(currentUserId)
        `when`(requestUserProvider.getCurrentUserRole()).thenReturn(UserRole.ADMIN)

        service = InvitationService(repository, requestUserProvider, kafkaTemplate, emailService)
    }

    @Test
    fun `createInvitation should save invitation`() {
        val invitation = Invitation(
            userId = userId,
            organizationId = organizationId,
            invitationMessage = "Test Message",
            createdBy = currentUserId,
            updatedBy = currentUserId,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        `when`(repository.findByUserIdAndOrganizationIdAndStatus(userId, organizationId, InvitationStatus.PENDING))
            .thenReturn(null)
        `when`(repository.findTopByUserIdAndOrganizationIdOrderByCreatedAtDesc(userId, organizationId))
            .thenReturn(null)
        `when`(repository.save(any(Invitation::class.java))).thenReturn(invitation)

        val saved = service.createInvitation(userId, organizationId, "Test Message")
        assertEquals(invitation, saved)
    }

    @Test
    fun `createInvitation should fail if pending invitation exists`() {
        val pendingInvitation = Invitation(
            userId = userId,
            organizationId = organizationId,
            invitationMessage = "Test Message",
            createdBy = currentUserId,
            updatedBy = currentUserId,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        `when`(repository.findByUserIdAndOrganizationIdAndStatus(userId, organizationId, InvitationStatus.PENDING))
            .thenReturn(pendingInvitation)

        assertFailsWith<IllegalArgumentException> {
            service.createInvitation(userId, organizationId, "Test Message")
        }
    }

    @Test
    fun `acceptInvitation should update status and send Kafka message`() {
        val invitationId = UUID.randomUUID()
        val invitation = Invitation(
            userId = currentUserId,
            organizationId = organizationId,
            invitationMessage = "Test Message",
            status = InvitationStatus.PENDING,
            createdBy = currentUserId,
            updatedBy = currentUserId,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        `when`(repository.findById(invitationId)).thenReturn(Optional.of(invitation))
        `when`(repository.save(any(Invitation::class.java))).thenReturn(invitation)

        val updated = service.acceptInvitation(invitationId)
        assertEquals(InvitationStatus.ACCEPTED, updated.status)
        verify(kafkaTemplate).send(eq("invitation-accepted"), anyString())
    }

    @Test
    fun `rejectInvitation should update status`() {
        val invitationId = UUID.randomUUID()
        val invitation = Invitation(
            userId = currentUserId,
            organizationId = organizationId,
            invitationMessage = "Test Message",
            status = InvitationStatus.PENDING,
            createdBy = currentUserId,
            updatedBy = currentUserId,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        `when`(repository.findById(invitationId)).thenReturn(Optional.of(invitation))
        `when`(repository.save(any(Invitation::class.java))).thenReturn(invitation)

        val rejected = service.rejectInvitation(invitationId)
        assertEquals(InvitationStatus.REJECTED, rejected.status)
    }

    @Test
    fun `expireInvitations should update old pending invitations`() {
        val oldInvitation = Invitation(
            userId = userId,
            organizationId = organizationId,
            invitationMessage = "Test Message",
            status = InvitationStatus.PENDING,
            createdBy = currentUserId,
            updatedBy = currentUserId,
            createdAt = LocalDateTime.now().minusDays(10),
            updatedAt = LocalDateTime.now().minusDays(10)
        )

        `when`(repository.findAllByStatus(InvitationStatus.PENDING)).thenReturn(listOf(oldInvitation))
        `when`(repository.save(any(Invitation::class.java))).thenReturn(oldInvitation)

        service.expireInvitations()

        assertEquals(InvitationStatus.EXPIRED, oldInvitation.status)
        assertEquals(service.SYSTEM_USER_ID, oldInvitation.updatedBy)
    }
}
