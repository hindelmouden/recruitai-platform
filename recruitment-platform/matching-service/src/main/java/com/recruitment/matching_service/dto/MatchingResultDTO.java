package com.recruitment.matching_service.dto;

import com.recruitment.matching_service.model.ApplicationStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MatchingResultDTO {
    
    // Identifiants
    private String id;
    private String cvId;
    private String jobId;
    private String userId;
    private String recruiterId;
    private String jobTitle;
    
    private String candidateEmail;
    private String candidateFirstName;
    // Score global
    private Double score;
    
    // Sous-scores détaillés (NOUVEAU)
    private Double profileScore;       // Score profil métier (sur 30)
    private Double skillsScore;        // Score compétences (sur 30)
    private Double experienceScore;    // Score expérience (sur 20)
    private Double educationScore;     // Score formation (sur 10)
    private Double softSkillsScore;    // Score soft skills (sur 10)
    
    // Profils détectés (NOUVEAU)
    private String candidateProfile;   // Ex: "DATA_SCIENTIST"
    private String jobProfile;         // Ex: "FULL_STACK_DEVELOPER"
    private String candidateProfileDisplay;  // Ex: "Data Scientist"
    private String jobProfileDisplay;        // Ex: "Développeur Full Stack"
    private Boolean profileCompatible;
    
    // Compétences
    private List<String> matchedSkills;
    private List<String> extractedSkills;
    private List<String> matchingSkills;
    private List<String> missingSkills;
    
    // Expérience (NOUVEAU)
    private Integer candidateYearsExperience;
    private String seniorityLevel;
    
    // Formation (NOUVEAU)
    private String educationLevel;
    private String educationLevelDisplay;
    
    // Recommandations
    private String recommendations;
    private List<String> strengths;
    private List<String> weaknesses;
    
    // Statut et date
    private ApplicationStatus status;
    private LocalDateTime calculatedAt;
}