package com.recruitment.job_service.dto;

import com.recruitment.job_service.model.JobStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JobOfferDTO {
    private String id;
    private String title;
    private String description;
    private List<String> requiredSkills;
    private String location;
    private String contractType;
    private String salaryRange;
    private String recruiterId;
    private JobStatus status;
    private LocalDateTime createdAt;
}