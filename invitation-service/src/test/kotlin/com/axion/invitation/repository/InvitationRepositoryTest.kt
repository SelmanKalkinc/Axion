package com.axion.invitation.repository

import com.axion.invitation.model.Invitation
import com.axion.invitation.model.InvitationStatus
import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.LocalDateTime
import java.util.*

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class InvitationRepositoryTest @Autowired constructor(
    private val invitationRepository: InvitationRepository,
    private val entityManager: EntityManager
) {

    companion object {
        @Container
        val postgres: PostgreSQLContainer<*> = PostgreSQLContainer("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test")

        @JvmStatic
        @DynamicPropertySource
        fun properties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgres::getJdbcUrl)
            registry.add("spring.datasource.username", postgres::getUsername)
            registry.add("spring.datasource.password", postgres::getPassword)
        }
    }

    private lateinit var invitation: Invitation
    private val userId: UUID = UUID.randomUUID()
    private val orgId: UUID = UUID.randomUUID()
    private val adminId: UUID = UUID.randomUUID()

    @BeforeEach
    fun setup() {
        invitationRepository.deleteAll()

        invitation = Invitation(
            id = UUID.randomUUID(),
            userId = userId,
            organizationId = orgId,
            status = InvitationStatus.PENDING,
            createdAt = LocalDateTime.now(),
            invitationMessage = "You are invited!",
            createdBy = adminId,
            updatedBy = adminId
        )

        invitationRepository.save(invitation)
    }

    @Test
    fun `findByUserIdAndOrganizationIdAndStatus should return correct invitation`() {
        val found = invitationRepository.findByUserIdAndOrganizationIdAndStatus(
            userId,
            orgId,
            InvitationStatus.PENDING
        )

        assertThat(found).isNotNull
        assertThat(found?.invitationMessage).isEqualTo("You are invited!")
    }

    @Test
    fun `findAllByStatus should return invitations with given status`() {
        val list = invitationRepository.findAllByStatus(InvitationStatus.PENDING)

        assertThat(list).hasSize(1)
        assertThat(list[0].id).isEqualTo(invitation.id)
    }

    @Test
    fun `findTopByUserIdAndOrganizationIdOrderByCreatedAtDesc should return latest invitation`() {
        invitation.status = InvitationStatus.ACCEPTED
        invitationRepository.save(invitation)

        entityManager.flush()
        entityManager.clear()

        val newInvitation = Invitation(
            id = UUID.randomUUID(),
            userId = userId,
            organizationId = orgId,
            status = InvitationStatus.PENDING,
            createdAt = LocalDateTime.now().plusMinutes(1),
            invitationMessage = "Second invite",
            createdBy = adminId,
            updatedBy = adminId
        )
        invitationRepository.save(newInvitation)

        entityManager.flush()

        val latest = invitationRepository.findTopByUserIdAndOrganizationIdOrderByCreatedAtDesc(userId, orgId)
        assertThat(latest).isNotNull
        assertThat(latest?.invitationMessage).isEqualTo("Second invite")
    }

    @Test
    fun `delete invitation should remove it from repository`() {
        invitationRepository.delete(invitation)

        val found = invitationRepository.findByUserIdAndOrganizationIdAndStatus(
            userId,
            orgId,
            InvitationStatus.PENDING
        )
        assertThat(found).isNull()
    }
}