package com.axion.invitation.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HealthController {

    @GetMapping("/healtz")
    fun healthz(): Map<String, String> {
        return mapOf("status" to "UP")
    }
}