package com.axion.invitation.service

import org.springframework.stereotype.Service

@Service
class EmailService {

    fun sendEmail(to: String, subject: String, body: String) {
        println("Sending email to $to")
        println("Subject: $subject")
        println("Body: $body")
    }
}
