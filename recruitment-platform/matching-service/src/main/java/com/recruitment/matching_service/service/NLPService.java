package com.recruitment.matching_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NLPService {

    // Liste de compétences techniques communes
    private static final Set<String> TECH_SKILLS = new HashSet<>(Arrays.asList(
        "java", "python", "javascript", "react", "angular", "spring", "node.js",
        "docker", "kubernetes", "aws", "azure", "postgresql", "mongodb", 
        "kafka", "elasticsearch", "git", "jenkins", "sql", "nosql",
        "microservices", "rest api", "graphql", "typescript", "vue.js"
    ));

    /**
     * Extrait les compétences d'un texte de CV
     */
    public List<String> extractSkills(String cvText) {
        if (cvText == null || cvText.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> foundSkills = new HashSet<>();
        String lowerText = cvText.toLowerCase();

        // 1. Chercher les compétences connues
        for (String skill : TECH_SKILLS) {
            if (lowerText.contains(skill.toLowerCase())) {
                foundSkills.add(skill);
            }
        }

        // 2. Chercher des patterns (années d'expérience, certifications)
        Pattern skillPattern = Pattern.compile(
            "\\b([A-Z][a-zA-Z]+(?:\\s+[A-Z][a-zA-Z]+)?)\\s*(?:\\(\\d+\\s*(?:ans?|years?)\\))?\\b"
        );
        Matcher matcher = skillPattern.matcher(cvText);
        while (matcher.find()) {
            String skill = matcher.group(1).toLowerCase();
            if (TECH_SKILLS.contains(skill)) {
                foundSkills.add(skill);
            }
        }

        log.info("Extracted {} skills from CV", foundSkills.size());
        return new ArrayList<>(foundSkills);
    }

    /**
     * Calcule le score de matching entre un CV et une offre
     */
    public double calculateMatchingScore(List<String> cvSkills, List<String> requiredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            return 0.0;
        }

        Set<String> cvSkillsLower = cvSkills.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        Set<String> requiredSkillsLower = requiredSkills.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        // Compter les compétences qui matchent
        long matchingCount = requiredSkillsLower.stream()
                .filter(cvSkillsLower::contains)
                .count();

        // Score = (compétences matchées / compétences requises) * 100
        double score = (double) matchingCount / requiredSkillsLower.size() * 100;

        log.info("Matching score: {}/100 ({} matching skills out of {})", 
                 score, matchingCount, requiredSkillsLower.size());
        
        return Math.round(score * 100.0) / 100.0; // Arrondir à 2 décimales
    }

    /**
     * Trouve les compétences manquantes
     */
    public List<String> findMissingSkills(List<String> cvSkills, List<String> requiredSkills) {
        Set<String> cvSkillsLower = cvSkills.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        return requiredSkills.stream()
                .filter(skill -> !cvSkillsLower.contains(skill.toLowerCase()))
                .collect(Collectors.toList());
    }
}