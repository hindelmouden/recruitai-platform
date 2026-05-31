package com.recruitment.matching_service.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ApplicationRequest {
    private String cvId;
    private String userId;
    private String jobId;
    private String recruiterId;
    private String jobTitle;
    private String cvText;
    private List<String> requiredSkills;
    private String jobDescription;  
    private String CandidateEmail;     
    private String CandidateFirstName;
}