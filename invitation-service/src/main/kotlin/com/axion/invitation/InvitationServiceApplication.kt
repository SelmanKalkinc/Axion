package com.axion.invitation

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class InvitationServiceApplication

fun main(args: Array<String>) {
    runApplication<InvitationServiceApplication>(*args)
}
