package com.axion.user.kafka;

import com.axion.user.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;


// Mostly AI Generated

@Component
public class UserKafkaListener {

    private final UserService userService;

    public UserKafkaListener(UserService userService) {
        this.userService = userService;
    }

    @KafkaListener(topics = "invitation-accepted", groupId = "user-service-group")
    public void handleInvitationAccepted(String message) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            InvitationAcceptedMessage msg = mapper.readValue(message, InvitationAcceptedMessage.class);
            userService.addOrganizationToUser(msg.userId, msg.organizationId);
        } catch (JsonProcessingException e) {
            System.err.println("Failed to parse Kafka message: " + e.getMessage());
        }
    }

    public static class InvitationAcceptedMessage {
        public UUID userId;
        public UUID organizationId;
    }
}

