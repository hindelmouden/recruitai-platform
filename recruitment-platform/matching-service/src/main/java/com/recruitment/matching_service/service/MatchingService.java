package com.recruitment.matching_service.service;

import com.recruitment.matching_service.dto.ApplicationRequest;
import com.recruitment.matching_service.dto.MatchingResultDTO;
import com.recruitment.matching_service.model.ApplicationStatus;
import com.recruitment.matching_service.model.MatchingResult;
import com.recruitment.matching_service.repository.MatchingResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MatchingService {
    
    private final NLPService nlpService;
    private final ProfileDetector profileDetector;
    private final ExperienceExtractor experienceExtractor;
    private final EducationExtractor educationExtractor;
    private final MatchingResultRepository matchingResultRepository;
    private final EmailService emailService; 

    // Pondérations des critères (somme = 100)
    private static final double WEIGHT_PROFILE = 30.0;
    private static final double WEIGHT_SKILLS = 30.0;
    private static final double WEIGHT_EXPERIENCE = 20.0;
    private static final double WEIGHT_EDUCATION = 10.0;
    private static final double WEIGHT_SOFT_SKILLS = 10.0;
    

    /**
     * MATCHING IA AVANCÉ - Multi-critères
     */
    public MatchingResultDTO matchCVWithJob(String cvText, List<String> requiredSkills) {
        return matchCVWithJob(cvText, requiredSkills, "", "");
    }

    /**
     * Version complète avec titre et description de l'offre
     */
    public MatchingResultDTO matchCVWithJob(String cvText, List<String> requiredSkills,
                                            String jobTitle, String jobDescription) {
        
        log.info("=== Démarrage du matching IA avancé ===");
        
        // 1. DÉTECTION DES PROFILS
        String candidateProfile = profileDetector.detectProfile(cvText);
        String jobProfileText = jobTitle + " " + jobDescription + " " + 
                                String.join(" ", requiredSkills);
        String jobProfile = profileDetector.detectProfile(jobProfileText);
        
        double profileCompatibility = profileDetector.calculateProfileCompatibility(
            candidateProfile, jobProfile
        );
        boolean profileCompatible = profileCompatibility >= 70;
        
        log.info("Profil candidat: {} | Profil offre: {} | Compatibilité: {}%",
                 candidateProfile, jobProfile, profileCompatibility);
        
        // 2. ANALYSE DES COMPÉTENCES
        List<String> cvSkills = nlpService.extractSkills(cvText);
        double skillsCompatibility = nlpService.calculateMatchingScore(cvSkills, requiredSkills);
        List<String> matchedSkills = getMatchingSkills(cvSkills, requiredSkills);
        List<String> missingSkills = nlpService.findMissingSkills(cvSkills, requiredSkills);
        
        log.info("Compétences candidat: {} | Requises: {} | Match: {}%",
                 cvSkills.size(), requiredSkills.size(), skillsCompatibility);
        
        // 3. ANALYSE DE L'EXPÉRIENCE
        int candidateYears = experienceExtractor.extractYearsOfExperience(cvText);
        int requiredYears = extractRequiredExperience(jobDescription);
        double experienceCompatibility = experienceExtractor.calculateExperienceScore(
            candidateYears, requiredYears
        );
        String seniorityLevel = experienceExtractor.getSeniorityLevel(candidateYears);
        
        log.info("Expérience: {} ans (requis: {}) | Score: {}%",
                 candidateYears, requiredYears, experienceCompatibility);
        
        // 4. ANALYSE DE LA FORMATION
        String educationLevel = educationExtractor.detectEducationLevel(cvText);
        double educationCompatibility = educationExtractor.calculateEducationScore(educationLevel);
        
        log.info("Formation: {} | Score: {}%", educationLevel, educationCompatibility);
        
        // 5. ANALYSE SOFT SKILLS
        double softSkillsScore = analyzeSoftSkills(cvText);
        
        // 6. CALCUL DU SCORE FINAL PONDÉRÉ
        double profileScore = (profileCompatibility * WEIGHT_PROFILE) / 100;
        double skillsScore = (skillsCompatibility * WEIGHT_SKILLS) / 100;
        double experienceScore = (experienceCompatibility * WEIGHT_EXPERIENCE) / 100;
        double educationScore = (educationCompatibility * WEIGHT_EDUCATION) / 100;
        double softSkillsFinalScore = (softSkillsScore * WEIGHT_SOFT_SKILLS) / 100;
        
        double finalScore = profileScore + skillsScore + experienceScore + 
                           educationScore + softSkillsFinalScore;
        finalScore = Math.round(finalScore * 100.0) / 100.0;
        
        log.info("=== SCORE FINAL: {}/100 ===", finalScore);
        log.info("  - Profil: {}/30 | Skills: {}/30 | Exp: {}/20 | Edu: {}/10 | Soft: {}/10",
                 profileScore, skillsScore, experienceScore, educationScore, softSkillsFinalScore);
        
        // 7. GÉNÉRER LES RECOMMANDATIONS
        List<String> strengths = identifyStrengths(profileCompatibility, skillsCompatibility,
                                                    experienceCompatibility, educationCompatibility);
        List<String> weaknesses = identifyWeaknesses(profileCompatibility, skillsCompatibility,
                                                      experienceCompatibility, missingSkills);
        String recommendations = generateAdvancedRecommendations(
            finalScore, candidateProfile, jobProfile, missingSkills,
            candidateYears, requiredYears
        );
        
        // 8. CONSTRUIRE LE DTO
        return MatchingResultDTO.builder()
                .score(finalScore)
                .profileScore(Math.round(profileScore * 100.0) / 100.0)
                .skillsScore(Math.round(skillsScore * 100.0) / 100.0)
                .experienceScore(Math.round(experienceScore * 100.0) / 100.0)
                .educationScore(Math.round(educationScore * 100.0) / 100.0)
                .softSkillsScore(Math.round(softSkillsFinalScore * 100.0) / 100.0)
                .candidateProfile(candidateProfile)
                .jobProfile(jobProfile)
                .candidateProfileDisplay(profileDetector.getProfileDisplayName(candidateProfile))
                .jobProfileDisplay(profileDetector.getProfileDisplayName(jobProfile))
                .profileCompatible(profileCompatible)
                .extractedSkills(cvSkills)
                .matchingSkills(matchedSkills)
                .missingSkills(missingSkills)
                .candidateYearsExperience(candidateYears)
                .seniorityLevel(seniorityLevel)
                .educationLevel(educationLevel)
                .educationLevelDisplay(educationExtractor.getEducationDisplayName(educationLevel))
                .strengths(strengths)
                .weaknesses(weaknesses)
                .recommendations(recommendations)
                .build();
    }

    /**
     * Postuler à une offre - utilise le matching avancé
     */
    public MatchingResultDTO applyToJob(ApplicationRequest request) {
        
        // Vérifier si déjà postulé
        boolean alreadyApplied = matchingResultRepository
            .findByUserIdAndJobId(request.getUserId(), request.getJobId())
            .isPresent();
        
        if (alreadyApplied) {
            throw new RuntimeException("Vous avez déjà postulé à cette offre");
        }
        
        // Calculer le matching avancé
        MatchingResultDTO matchingResult = matchCVWithJob(
            request.getCvText(),
            request.getRequiredSkills(),
            request.getJobTitle(),
            ""
        );
        
        // Sauvegarder TOUS les détails
        MatchingResult application = MatchingResult.builder()
                .cvId(request.getCvId())
                .userId(request.getUserId())
                .jobId(request.getJobId())
                .candidateEmail(request.getCandidateEmail())      
                .candidateFirstName(request.getCandidateFirstName()) 
                .recruiterId(request.getRecruiterId())
                .jobTitle(request.getJobTitle())
                .score(matchingResult.getScore())
                // Sous-scores
                .profileScore(matchingResult.getProfileScore())
                .skillsScore(matchingResult.getSkillsScore())
                .experienceScore(matchingResult.getExperienceScore())
                .educationScore(matchingResult.getEducationScore())
                .softSkillsScore(matchingResult.getSoftSkillsScore())
                // Profils
                .candidateProfile(matchingResult.getCandidateProfile())
                .jobProfile(matchingResult.getJobProfile())
                .candidateProfileDisplay(matchingResult.getCandidateProfileDisplay())
                .jobProfileDisplay(matchingResult.getJobProfileDisplay())
                .profileCompatible(matchingResult.getProfileCompatible())
                // Expérience et formation
                .candidateYearsExperience(matchingResult.getCandidateYearsExperience())
                .seniorityLevel(matchingResult.getSeniorityLevel())
                .educationLevel(matchingResult.getEducationLevel())
                .educationLevelDisplay(matchingResult.getEducationLevelDisplay())
                // Compétences
                .matchedSkills(matchingResult.getMatchingSkills())
                .missingSkills(matchingResult.getMissingSkills())
                // Recommandations
                .recommendations(matchingResult.getRecommendations())
                .status(ApplicationStatus.PENDING)
                .build();
        
        MatchingResult saved = matchingResultRepository.save(application);
        log.info("Candidature enregistrée avec détails complets: {}", saved.getId());
        
        // Retourner avec toutes les infos
        matchingResult.setId(saved.getId());
        matchingResult.setCvId(saved.getCvId());
        matchingResult.setJobId(saved.getJobId());
        matchingResult.setUserId(saved.getUserId());
        matchingResult.setStatus(saved.getStatus());
        matchingResult.setCalculatedAt(saved.getCalculatedAt());
        
        return matchingResult;
    }

    public List<MatchingResultDTO> getResultsByJob(String jobId) {
        return matchingResultRepository.findByJobIdOrderByScoreDesc(jobId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<MatchingResultDTO> getResultsByUser(String userId) {
        return matchingResultRepository.findByUserId(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    // ==================== MÉTHODES PRIVÉES ====================

    private List<String> getMatchingSkills(List<String> cvSkills, List<String> requiredSkills) {
        Set<String> cvSkillsLower = cvSkills.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        
        return requiredSkills.stream()
                .filter(skill -> cvSkillsLower.contains(skill.toLowerCase()))
                .collect(Collectors.toList());
    }

    private int extractRequiredExperience(String jobDescription) {
        if (jobDescription == null || jobDescription.isEmpty()) return 0;
        
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
            "(\\d+)\\s*(ans?|années?|years?)\\s*d'?expérience");
        java.util.regex.Matcher matcher = pattern.matcher(jobDescription.toLowerCase());
        
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return 0;
    }

    private double analyzeSoftSkills(String cvText) {
        if (cvText == null || cvText.isEmpty()) return 50.0;
        
        String lowerText = cvText.toLowerCase();
        String[] softSkills = {
            "équipe", "team", "communication", "leadership", "agile",
            "scrum", "autonome", "rigoureux", "créatif", "adaptab",
            "problem solving", "résolution"
        };
        
        int found = 0;
        for (String skill : softSkills) {
            if (lowerText.contains(skill)) found++;
        }
        
        return Math.min(100.0, (found * 100.0 / 5)); // 5+ soft skills = 100%
    }

    private List<String> identifyStrengths(double profileScore, double skillsScore,
                                           double expScore, double eduScore) {
        List<String> strengths = new ArrayList<>();
        
        if (profileScore >= 70) strengths.add("✅ Profil métier compatible");
        if (skillsScore >= 70) strengths.add("✅ Excellentes compétences techniques");
        if (expScore >= 80) strengths.add("✅ Expérience suffisante");
        if (eduScore >= 80) strengths.add("✅ Formation de haut niveau");
        
        return strengths;
    }

    private List<String> identifyWeaknesses(double profileScore, double skillsScore,
                                            double expScore, List<String> missingSkills) {
        List<String> weaknesses = new ArrayList<>();
        
        if (profileScore < 50) weaknesses.add("❌ Profil métier non compatible");
        if (skillsScore < 50) weaknesses.add("❌ Compétences techniques insuffisantes");
        if (expScore < 50) weaknesses.add("⚠️ Expérience limitée pour ce poste");
        if (!missingSkills.isEmpty() && missingSkills.size() > 3) {
            weaknesses.add("⚠️ Plusieurs compétences manquantes");
        }
        
        return weaknesses;
    }

    private String generateAdvancedRecommendations(double score, String candidateProfile,
                                                   String jobProfile, List<String> missingSkills,
                                                   int candidateYears, int requiredYears) {
        StringBuilder rec = new StringBuilder();
        
        if (score >= 80) {
            rec.append("🌟 Excellent match ! Vous êtes un candidat idéal pour ce poste.\n\n");
        } else if (score >= 60) {
            rec.append("👍 Bon profil. Vous avez de bonnes chances pour ce poste.\n\n");
        } else if (score >= 40) {
            rec.append("⚠️ Match partiel. Quelques points à améliorer.\n\n");
        } else {
            rec.append("❌ Ce poste ne correspond pas vraiment à votre profil.\n\n");
        }
        
        // Profil
        if (!candidateProfile.equals(jobProfile) && !candidateProfile.equals("UNKNOWN")) {
            rec.append("📊 Analyse du profil:\n");
            rec.append("• Votre profil: ").append(profileDetector.getProfileDisplayName(candidateProfile)).append("\n");
            rec.append("• Profil recherché: ").append(profileDetector.getProfileDisplayName(jobProfile)).append("\n");
            
            if (score < 60) {
                rec.append("💡 Cherchez des offres correspondant à votre profil ").append(profileDetector.getProfileDisplayName(candidateProfile)).append(".\n\n");
            }
        }
        
        // Compétences manquantes
        if (!missingSkills.isEmpty()) {
            rec.append("🎯 Compétences à développer:\n");
            rec.append(String.join(", ", missingSkills));
            rec.append("\n\n");
        }
        
        // Expérience
        if (requiredYears > 0 && candidateYears < requiredYears) {
            rec.append("📈 L'offre demande ").append(requiredYears).append(" ans d'expérience, vous avez ").append(candidateYears).append(" ans.\n");
        }
        
        return rec.toString();
    }

    private MatchingResultDTO toDTO(MatchingResult result) {
        return MatchingResultDTO.builder()
                .id(result.getId())
                .cvId(result.getCvId())
                .jobId(result.getJobId())
                .userId(result.getUserId())
                .recruiterId(result.getRecruiterId())
                .jobTitle(result.getJobTitle())
                .score(result.getScore())
                .candidateEmail(result.getCandidateEmail())
                .candidateFirstName(result.getCandidateFirstName())
                // Sous-scores
                .profileScore(result.getProfileScore())
                .skillsScore(result.getSkillsScore())
                .experienceScore(result.getExperienceScore())
                .educationScore(result.getEducationScore())
                .softSkillsScore(result.getSoftSkillsScore())
                // Profils
                .candidateProfile(result.getCandidateProfile())
                .jobProfile(result.getJobProfile())
                .candidateProfileDisplay(result.getCandidateProfileDisplay())
                .jobProfileDisplay(result.getJobProfileDisplay())
                .profileCompatible(result.getProfileCompatible())
                // Expérience et formation
                .candidateYearsExperience(result.getCandidateYearsExperience())
                .seniorityLevel(result.getSeniorityLevel())
                .educationLevel(result.getEducationLevel())
                .educationLevelDisplay(result.getEducationLevelDisplay())
                // Compétences
                .matchingSkills(result.getMatchedSkills())
                .matchedSkills(result.getMatchedSkills())
                .missingSkills(result.getMissingSkills())
                // Recommandations
                .recommendations(result.getRecommendations())
                .status(result.getStatus())
                .calculatedAt(result.getCalculatedAt())
                .build();
    }
    
    /**
     * Mettre à jour le statut d'une candidature
     */
    public MatchingResultDTO updateApplicationStatus(String id, String newStatus) {
        MatchingResult application = matchingResultRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidature introuvable"));
        
        try {
            ApplicationStatus status = ApplicationStatus.valueOf(newStatus);
            application.setStatus(status);
            MatchingResult saved = matchingResultRepository.save(application);
            
            log.info("Statut candidature {} mis à jour: {}", id, newStatus);
            
            // 📧 ENVOYER EMAIL AU CANDIDAT
            try {
                String email = application.getCandidateEmail();
                String firstName = application.getCandidateFirstName() != null 
                    ? application.getCandidateFirstName() 
                    : "Candidat";
                String jobTitle = application.getJobTitle();
                
                if (email != null && !email.isEmpty()) {
                    if (status == ApplicationStatus.ACCEPTED) {
                        emailService.sendAcceptanceEmail(email, firstName, jobTitle, application.getScore());
                        log.info("📧 Email d'acceptation envoyé à {}", email);
                    } else if (status == ApplicationStatus.REJECTED) {
                        emailService.sendRejectionEmail(email, firstName, jobTitle);
                        log.info("📧 Email de refus envoyé à {}", email);
                    }
                } else {
                    log.warn("⚠️ Pas d'email pour notifier le candidat");
                }
            } catch (Exception e) {
                log.error("❌ Erreur envoi email (continue): {}", e.getMessage());
            }
            
            return toDTO(saved);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Statut invalide: " + newStatus);
        }
    }
    
    /**
     * Stats pour le dashboard RH
     */
    public Map<String, Object> getRecruiterStats(String recruiterId) {
        Map<String, Object> stats = new HashMap<>();
        
        // Toutes les candidatures pour ce recruteur
        List<MatchingResult> allApplications = matchingResultRepository
            .findByRecruiterIdOrderByCalculatedAtDesc(recruiterId);
        
        stats.put("totalApplications", allApplications.size());
        
        // Compter par statut
        long pending = allApplications.stream()
            .filter(a -> a.getStatus() == ApplicationStatus.PENDING).count();
        long accepted = allApplications.stream()
            .filter(a -> a.getStatus() == ApplicationStatus.ACCEPTED).count();
        long rejected = allApplications.stream()
            .filter(a -> a.getStatus() == ApplicationStatus.REJECTED).count();
        long reviewed = allApplications.stream()
            .filter(a -> a.getStatus() == ApplicationStatus.REVIEWED).count();
        
        stats.put("pending", pending);
        stats.put("accepted", accepted);
        stats.put("rejected", rejected);
        stats.put("reviewed", reviewed);
        
        // Score moyen
        double avgScore = allApplications.stream()
            .mapToDouble(a -> a.getScore() != null ? a.getScore() : 0)
            .average()
            .orElse(0);
        stats.put("averageScore", Math.round(avgScore * 10) / 10.0);
        
        // Candidatures par offre (Top 5)
        Map<String, Long> byJob = allApplications.stream()
            .filter(a -> a.getJobTitle() != null)
            .collect(Collectors.groupingBy(
                MatchingResult::getJobTitle,
                Collectors.counting()
            ));
        
        List<Map<String, Object>> topJobs = byJob.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(5)
            .map(e -> {
                Map<String, Object> m = new HashMap<>();
                m.put("title", e.getKey());
                m.put("count", e.getValue());
                return m;
            })
            .collect(Collectors.toList());
        
        stats.put("topJobs", topJobs);
        
        // Top compétences (à partir des matchedSkills)
        Map<String, Long> skillsCount = new HashMap<>();
        for (MatchingResult app : allApplications) {
            if (app.getMatchedSkills() != null) {
                for (String skill : app.getMatchedSkills()) {
                    skillsCount.merge(skill, 1L, Long::sum);
                }
            }
        }
        
        List<Map<String, Object>> topSkills = skillsCount.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(10)
            .map(e -> {
                Map<String, Object> m = new HashMap<>();
                m.put("skill", e.getKey());
                m.put("count", e.getValue());
                return m;
            })
            .collect(Collectors.toList());
        
        stats.put("topSkills", topSkills);
        
        return stats;
    }
    
    public Map<String, Object> getGlobalApplicationStats() {
        Map<String, Object> stats = new HashMap<>();
        List<MatchingResult> all = matchingResultRepository.findAll();
        
        stats.put("totalApplications", all.size());
        stats.put("pending", all.stream().filter(a -> a.getStatus() == ApplicationStatus.PENDING).count());
        stats.put("accepted", all.stream().filter(a -> a.getStatus() == ApplicationStatus.ACCEPTED).count());
        stats.put("rejected", all.stream().filter(a -> a.getStatus() == ApplicationStatus.REJECTED).count());
        stats.put("reviewed", all.stream().filter(a -> a.getStatus() == ApplicationStatus.REVIEWED).count());
        
        // Score moyen
        double avgScore = all.stream()
            .mapToDouble(a -> a.getScore() != null ? a.getScore() : 0)
            .average()
            .orElse(0);
        stats.put("averageScore", Math.round(avgScore * 10) / 10.0);
        
        // Top compétences
        Map<String, Long> skillsCount = new HashMap<>();
        for (MatchingResult app : all) {
            if (app.getMatchedSkills() != null) {
                for (String skill : app.getMatchedSkills()) {
                    skillsCount.merge(skill, 1L, Long::sum);
                }
            }
        }
        
        List<Map<String, Object>> topSkills = skillsCount.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(10)
            .map(e -> {
                Map<String, Object> m = new HashMap<>();
                m.put("skill", e.getKey());
                m.put("count", e.getValue());
                return m;
            })
            .collect(Collectors.toList());
        
        stats.put("topSkills", topSkills);
        
        return stats;
    }
}