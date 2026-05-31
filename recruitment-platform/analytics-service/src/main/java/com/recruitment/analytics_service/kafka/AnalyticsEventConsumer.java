package com.recruitment.analytics_service.kafka;

import com.recruitment.analytics_service.dto.AnalyticsEventDTO;
import com.recruitment.analytics_service.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class AnalyticsEventConsumer {

    private final AnalyticsService analyticsService;

    @KafkaListener(topics = "user-created", groupId = "analytics-service-group")
    public void onUserCreated(Map<String, Object> event) {
        analyticsService.saveEvent(AnalyticsEventDTO.builder()
                .eventType("USER_CREATED")
                .userId((String) event.get("userId"))
                .build());
        log.info("Analytics: USER_CREATED saved");
    }

    @KafkaListener(topics = "cv-uploaded", groupId = "analytics-service-group")
    public void onCVUploaded(Map<String, Object> event) {
        analyticsService.saveEvent(AnalyticsEventDTO.builder()
                .eventType("CV_UPLOADED")
                .userId((String) event.get("userId"))
                .cvId((String) event.get("cvId"))
                .build());
        log.info("Analytics: CV_UPLOADED saved");
    }

    @KafkaListener(topics = "job-published", groupId = "analytics-service-group")
    public void onJobPublished(Map<String, Object> event) {
        analyticsService.saveEvent(AnalyticsEventDTO.builder()
                .eventType("JOB_PUBLISHED")
                .jobId((String) event.get("jobId"))
                .userId((String) event.get("recruiterId"))
                .build());
        log.info("Analytics: JOB_PUBLISHED saved");
    }

    @KafkaListener(topics = "matching-completed", groupId = "analytics-service-group")
    public void onMatchingCompleted(Map<String, Object> event) {
        Double score = event.get("score") != null ?
                Double.parseDouble(event.get("score").toString()) : null;
        analyticsService.saveEvent(AnalyticsEventDTO.builder()
                .eventType("MATCHING_COMPLETED")
                .cvId((String) event.get("cvId"))
                .jobId((String) event.get("jobId"))
                .matchingScore(score)
                .build());
        log.info("Analytics: MATCHING_COMPLETED saved");
    }
}