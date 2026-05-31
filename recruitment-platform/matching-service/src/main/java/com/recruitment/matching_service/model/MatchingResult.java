package com.recruitment.matching_service.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "matching_results")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MatchingResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String cvId;

    @Column(nullable = false)
    private String jobId;

    @Column(nullable = false)
    private String userId;

    private String recruiterId;
    private String jobTitle;
    
    private String candidateEmail;      
    private String candidateFirstName;  
    
    // Score global
    private Double score;
    
    // Sous-scores (NOUVEAU)
    private Double profileScore;
    private Double skillsScore;
    private Double experienceScore;
    private Double educationScore;
    private Double softSkillsScore;
    
    // Profils détectés (NOUVEAU)
    private String candidateProfile;
    private String jobProfile;
    private String candidateProfileDisplay;
    private String jobProfileDisplay;
    private Boolean profileCompatible;
    
    // Expérience (NOUVEAU)
    private Integer candidateYearsExperience;
    private String seniorityLevel;
    
    // Formation (NOUVEAU)
    private String educationLevel;
    private String educationLevelDisplay;
    
    // Compétences
    @ElementCollection
    @CollectionTable(name = "matched_skills", joinColumns = @JoinColumn(name = "result_id"))
    @Column(name = "skill")
    private List<String> matchedSkills;
    
    @ElementCollection
    @CollectionTable(name = "missing_skills", joinColumns = @JoinColumn(name = "result_id"))
    @Column(name = "skill")
    private List<String> missingSkills;
    
    // Recommandations
    @Column(columnDefinition = "TEXT")
    private String recommendations;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    private LocalDateTime calculatedAt;

    @PrePersist
    protected void onCreate() {
        calculatedAt = LocalDateTime.now();
        if (status == null) {
            status = ApplicationStatus.PENDING;
        }
    }
}