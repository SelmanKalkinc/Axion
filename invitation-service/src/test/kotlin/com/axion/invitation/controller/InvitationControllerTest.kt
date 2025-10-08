package com.axion.invitation.controller

import com.axion.invitation.model.Invitation
import com.axion.invitation.model.InvitationStatus
import com.axion.invitation.service.InvitationService
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.mockito.kotlin.any
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.FilterType
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.util.*

// Mostly AI generated

@WebMvcTest(
    controllers = [InvitationController::class],
    excludeFilters = [ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = [com.axion.invitation.security.JwtAuthenticationFilter::class]
    )]
)
@AutoConfigureMockMvc(addFilters = false)
class InvitationControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockBean
    lateinit var invitationService: InvitationService

    @Test
    fun `should create invitation`() {
        val invitation = Invitation(
            id = UUID.randomUUID(),
            userId = UUID.randomUUID(),
            organizationId = UUID.randomUUID(),
            invitationMessage = "Welcome!",
            status = InvitationStatus.PENDING,
            createdBy = UUID.randomUUID(),
            updatedBy = UUID.randomUUID()
        )

        `when`(invitationService.createInvitation(any(), any(), any())).thenReturn(invitation)

        mockMvc.perform(
            post("/invitations")
                .param("userId", invitation.userId.toString())
                .param("organizationId", invitation.organizationId.toString())
                .param("message", invitation.invitationMessage ?: "")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(invitation.id.toString()))
            .andExpect(jsonPath("$.status").value("PENDING"))
    }

    @Test
    fun `should accept invitation`() {
        val invitation = Invitation(
            id = UUID.randomUUID(),
            userId = UUID.randomUUID(),
            organizationId = UUID.randomUUID(),
            status = InvitationStatus.ACCEPTED,
            createdBy = UUID.randomUUID(),
            updatedBy = UUID.randomUUID(),
            invitationMessage = "Welcome!"
        )

        `when`(invitationService.acceptInvitation(any())).thenReturn(invitation)

        mockMvc.perform(
            patch("/invitations/${invitation.id}/accept")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("ACCEPTED"))
    }

    @Test
    fun `should reject invitation`() {
        val invitation = Invitation(
            id = UUID.randomUUID(),
            userId = UUID.randomUUID(),
            organizationId = UUID.randomUUID(),
            status = InvitationStatus.REJECTED,
            createdBy = UUID.randomUUID(),
            updatedBy = UUID.randomUUID(),
            invitationMessage = "Welcome!"
        )

        `when`(invitationService.rejectInvitation(any())).thenReturn(invitation)

        mockMvc.perform(
            patch("/invitations/${invitation.id}/reject")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("REJECTED"))
    }
}
