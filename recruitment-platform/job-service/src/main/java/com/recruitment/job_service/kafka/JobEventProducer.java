package com.recruitment.job_service.kafka;

import com.recruitment.job_service.model.JobOffer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.job-published}")
    private String jobPublishedTopic;

    @Value("${kafka.topics.job-closed}")
    private String jobClosedTopic;

    public void sendJobPublishedEvent(JobOffer job) {
        Map<String, Object> event = Map.of(
            "eventType", "JOB_PUBLISHED",
            "jobId", job.getId(),
            "title", job.getTitle(),
            "requiredSkills", job.getRequiredSkills(),
            "recruiterId", job.getRecruiterId()
        );
        kafkaTemplate.send(jobPublishedTopic, job.getId(), event);
        log.info("Sent JOB_PUBLISHED event for job: {}", job.getId());
    }

    public void sendJobClosedEvent(JobOffer job) {
        Map<String, Object> event = Map.of(
            "eventType", "JOB_CLOSED",
            "jobId", job.getId(),
            "title", job.getTitle()
        );
        kafkaTemplate.send(jobClosedTopic, job.getId(), event);
        log.info("Sent JOB_CLOSED event for job: {}", job.getId());
    }
}