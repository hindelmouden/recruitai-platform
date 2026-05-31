package com.recruitment.analytics_service.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class AnalyticsEventDTO {
    private String id;
    private String eventType;
    private String userId;
    private String jobId;
    private String cvId;
    private Double matchingScore;
    private String metadata;
    private LocalDateTime createdAt;
}