package com.recruitment.matching_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class ProfileDetector {

    /**
     * Profils métiers détectables avec leurs mots-clés caractéristiques
     */
    private static final Map<String, List<String>> PROFILE_KEYWORDS = new HashMap<>() {{
        
        put("DATA_SCIENTIST", Arrays.asList(
            "data scientist", "machine learning", "deep learning", "tensorflow",
            "pytorch", "scikit-learn", "pandas", "numpy", "data analysis",
            "statistique", "modélisation", "regression", "classification",
            "neural network", "ai engineer", "ml engineer"
        ));
        
        put("DATA_ENGINEER", Arrays.asList(
            "data engineer", "etl", "spark", "hadoop", "airflow", "kafka",
            "data pipeline", "big data", "data warehouse", "snowflake",
            "databricks", "data lake"
        ));
        
        put("FULL_STACK_DEVELOPER", Arrays.asList(
            "full stack", "fullstack", "full-stack", "java", "spring boot",
            "angular", "react", "vue", "node.js", "express", "frontend",
            "backend", "rest api", "web developer"
        ));
        
        put("BACKEND_DEVELOPER", Arrays.asList(
            "backend developer", "back-end", "java developer", "spring",
            "python developer", "django", "flask", "node.js", "api rest",
            "microservices", "hibernate", "jpa"
        ));
        
        put("FRONTEND_DEVELOPER", Arrays.asList(
            "frontend developer", "front-end", "angular developer",
            "react developer", "vue.js", "html", "css", "sass", "tailwind",
            "ui developer", "javascript", "typescript"
        ));
        
        put("MOBILE_DEVELOPER", Arrays.asList(
            "mobile developer", "android", "ios", "swift", "kotlin",
            "react native", "flutter", "ionic", "xamarin", "mobile app"
        ));
        
        put("DEVOPS_ENGINEER", Arrays.asList(
            "devops", "sre", "site reliability", "docker", "kubernetes",
            "k8s", "jenkins", "ci/cd", "terraform", "ansible", "aws",
            "azure", "gcp", "cloud engineer", "infrastructure"
        ));
        
        put("CYBERSECURITY", Arrays.asList(
            "cybersecurity", "cyber security", "sécurité", "pentester",
            "ethical hacking", "soc analyst", "siem", "firewall",
            "cryptography", "iso 27001", "owasp"
        ));
        
        put("QA_TESTER", Arrays.asList(
            "qa engineer", "tester", "testeur", "selenium", "cypress",
            "test automation", "manual testing", "junit", "testng",
            "quality assurance"
        ));
        
        put("PRODUCT_MANAGER", Arrays.asList(
            "product manager", "product owner", "scrum master", "agile",
            "roadmap", "user stories", "stakeholder", "jira", "confluence"
        ));
    }};

    /**
     * Détecte le profil principal à partir d'un texte (CV ou description d'offre)
     */
    public String detectProfile(String text) {
        if (text == null || text.isEmpty()) {
            return "UNKNOWN";
        }

        String lowerText = text.toLowerCase();
        Map<String, Integer> scores = new HashMap<>();

        // Calculer un score pour chaque profil
        for (Map.Entry<String, List<String>> entry : PROFILE_KEYWORDS.entrySet()) {
            String profile = entry.getKey();
            int score = 0;
            
            for (String keyword : entry.getValue()) {
                if (lowerText.contains(keyword)) {
                    score++;
                }
            }
            
            scores.put(profile, score);
        }

        // Trouver le profil avec le score le plus élevé
        String bestProfile = scores.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("UNKNOWN");

        log.info("Profil détecté: {} (scores: {})", bestProfile, scores);
        return bestProfile;
    }

    /**
     * Calcule la compatibilité entre 2 profils (sur 100)
     */
    public double calculateProfileCompatibility(String cvProfile, String jobProfile) {
        if (cvProfile.equals(jobProfile)) {
            return 100.0; // Profils identiques
        }

        if (cvProfile.equals("UNKNOWN") || jobProfile.equals("UNKNOWN")) {
            return 50.0; // Pas assez d'infos
        }

        // Profils similaires (même domaine)
        if (areSimilarProfiles(cvProfile, jobProfile)) {
            return 70.0;
        }

        // Profils compatibles (peuvent se transférer)
        if (areCompatibleProfiles(cvProfile, jobProfile)) {
            return 50.0;
        }

        // Profils incompatibles
        return 20.0;
    }

    /**
     * Profils dans le même domaine (ex: Data Scientist et Data Engineer)
     */
    private boolean areSimilarProfiles(String p1, String p2) {
        Set<Set<String>> similarGroups = Set.of(
            Set.of("DATA_SCIENTIST", "DATA_ENGINEER"),
            Set.of("FULL_STACK_DEVELOPER", "BACKEND_DEVELOPER", "FRONTEND_DEVELOPER"),
            Set.of("DEVOPS_ENGINEER", "BACKEND_DEVELOPER")
        );

        return similarGroups.stream()
                .anyMatch(group -> group.contains(p1) && group.contains(p2));
    }

    /**
     * Profils transférables (différents domaines mais compétences communes)
     */
    private boolean areCompatibleProfiles(String p1, String p2) {
        Set<Set<String>> compatibleGroups = Set.of(
            Set.of("FULL_STACK_DEVELOPER", "MOBILE_DEVELOPER"),
            Set.of("BACKEND_DEVELOPER", "DEVOPS_ENGINEER"),
            Set.of("DATA_ENGINEER", "BACKEND_DEVELOPER")
        );

        return compatibleGroups.stream()
                .anyMatch(group -> group.contains(p1) && group.contains(p2));
    }

    /**
     * Retourne le nom convivial d'un profil
     */
    public String getProfileDisplayName(String profile) {
        return switch (profile) {
            case "DATA_SCIENTIST" -> "Data Scientist";
            case "DATA_ENGINEER" -> "Data Engineer";
            case "FULL_STACK_DEVELOPER" -> "Développeur Full Stack";
            case "BACKEND_DEVELOPER" -> "Développeur Backend";
            case "FRONTEND_DEVELOPER" -> "Développeur Frontend";
            case "MOBILE_DEVELOPER" -> "Développeur Mobile";
            case "DEVOPS_ENGINEER" -> "Ingénieur DevOps";
            case "CYBERSECURITY" -> "Expert Cybersécurité";
            case "QA_TESTER" -> "QA / Testeur";
            case "PRODUCT_MANAGER" -> "Product Manager";
            default -> "Profil inconnu";
        };
    }
}