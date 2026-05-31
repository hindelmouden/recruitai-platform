package com.recruitment.matching_service.kafka;

import com.recruitment.matching_service.service.MatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class MatchingEventConsumer {

    private final MatchingService matchingService;

    @KafkaListener(topics = "cv-parsed", groupId = "matching-service-group")
    public void onCVParsed(Map<String, Object> event) {
        log.info("Received CV_PARSED event: {}", event);
        // Stocker temporairement le CV parsé pour matching futur
        String cvId = (String) event.get("cvId");
        String userId = (String) event.get("userId");
        String extractedText = (String) event.get("extractedText");
        log.info("CV ready for matching: cvId={}, userId={}", cvId, userId);
    }

    @KafkaListener(topics = "job-published", groupId = "matching-service-group")
    public void onJobPublished(Map<String, Object> event) {
        log.info("Received JOB_PUBLISHED event: {}", event);
        String jobId = (String) event.get("jobId");
        String recruiterId = (String) event.get("recruiterId");

        @SuppressWarnings("unchecked")
        List<String> requiredSkills = (List<String>) event.get("requiredSkills");

        log.info("Job published, triggering matching: jobId={}", jobId);
    }
}