package com.recruitment.cv_service.kafka;

import com.recruitment.cv_service.model.CV;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class CVEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.cv-uploaded}")
    private String cvUploadedTopic;

    @Value("${kafka.topics.cv-parsed}")
    private String cvParsedTopic;

    public void sendCVUploadedEvent(CV cv) {
        Map<String, Object> event = Map.of(
            "eventType", "CV_UPLOADED",
            "cvId", cv.getId(),
            "userId", cv.getUserId(),
            "fileName", cv.getFileName()
        );
        kafkaTemplate.send(cvUploadedTopic, cv.getId(), event);
        log.info("Sent CV_UPLOADED event for cv: {}", cv.getId());
    }

    public void sendCVParsedEvent(CV cv) {
        Map<String, Object> event = Map.of(
            "eventType", "CV_PARSED",
            "cvId", cv.getId(),
            "userId", cv.getUserId(),
            "extractedText", cv.getExtractedText()
        );
        kafkaTemplate.send(cvParsedTopic, cv.getId(), event);
        log.info("Sent CV_PARSED event for cv: {}", cv.getId());
    }
}