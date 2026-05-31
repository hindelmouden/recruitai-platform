package com.recruitment.notification_service.kafka;

import com.recruitment.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "user-created", groupId = "notification-service-group")
    public void onUserCreated(Map<String, Object> event) {
        log.info("Received USER_CREATED event: {}", event);
        String userId = (String) event.get("userId");
        String email = (String) event.get("email");
        String firstName = (String) event.get("firstName");

        notificationService.sendEmail(
            userId,
            email,
            "Bienvenue sur Recruitment Platform !",
            "Bonjour " + firstName + ",\n\nVotre compte a été créé avec succès.\n\nBonne chance dans votre recherche !"
        );
    }

    @KafkaListener(topics = "job-published", groupId = "notification-service-group")
    public void onJobPublished(Map<String, Object> event) {
        log.info("Received JOB_PUBLISHED event: {}", event);
        String jobId = (String) event.get("jobId");
        String title = (String) event.get("title");
        String recruiterId = (String) event.get("recruiterId");

        notificationService.sendEmail(
            recruiterId,
            recruiterId + "@test.com",
            "Offre publiée avec succès",
            "Votre offre \"" + title + "\" (ID: " + jobId + ") est maintenant publiée."
        );
    }
}