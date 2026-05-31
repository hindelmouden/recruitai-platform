package com.recruitment.user_service.kafka;

import com.recruitment.user_service.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.user-created}")
    private String userCreatedTopic;

    @Value("${kafka.topics.user-updated}")
    private String userUpdatedTopic;

    public void sendUserCreatedEvent(User user) {
        Map<String, Object> event = Map.of(
            "eventType", "USER_CREATED",
            "userId", user.getId(),
            "email", user.getEmail(),
            "role", user.getRole().name()
        );
        kafkaTemplate.send(userCreatedTopic, user.getId(), event);
        log.info("Sent USER_CREATED event for user: {}", user.getId());
    }

    public void sendUserUpdatedEvent(User user) {
        Map<String, Object> event = Map.of(
            "eventType", "USER_UPDATED",
            "userId", user.getId(),
            "email", user.getEmail()
        );
        kafkaTemplate.send(userUpdatedTopic, user.getId(), event);
        log.info("Sent USER_UPDATED event for user: {}", user.getId());
    }
}
