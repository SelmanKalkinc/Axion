package com.axion.invitation.controller

import com.axion.invitation.model.Invitation
import com.axion.invitation.service.InvitationService
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/invitations")
class InvitationController(private val service: InvitationService) {

    @PostMapping
    fun createInvitation(@RequestParam userId: UUID,
                         @RequestParam organizationId: UUID,
                         @RequestParam(required = false) message: String?): Invitation {
        return service.createInvitation(userId, organizationId, message)
    }

    @PatchMapping("/{id}/accept")
    fun acceptInvitation(@PathVariable id: UUID): Invitation {
        return service.acceptInvitation(id)
    }

    @PatchMapping("/{id}/reject")
    fun rejectInvitation(@PathVariable id: UUID): Invitation {
        return service.rejectInvitation(id)
    }
}
