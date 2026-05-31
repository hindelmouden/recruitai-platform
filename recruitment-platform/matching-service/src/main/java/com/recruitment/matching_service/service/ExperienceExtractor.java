package com.recruitment.matching_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class ExperienceExtractor {

    /**
     * Extrait le nombre d'années d'expérience à partir du CV
     */
    public int extractYearsOfExperience(String cvText) {
        if (cvText == null || cvText.isEmpty()) {
            return 0;
        }

        String lowerText = cvText.toLowerCase();
        int maxYears = 0;

        // Pattern 1: "X années d'expérience" ou "X ans d'expérience"
        Pattern pattern1 = Pattern.compile("(\\d+)\\s*(ans?|années?)\\s*d'?expérience");
        Matcher matcher1 = pattern1.matcher(lowerText);
        while (matcher1.find()) {
            int years = Integer.parseInt(matcher1.group(1));
            maxYears = Math.max(maxYears, years);
        }

        // Pattern 2: "X years of experience"
        Pattern pattern2 = Pattern.compile("(\\d+)\\s*years?\\s*of\\s*experience");
        Matcher matcher2 = pattern2.matcher(lowerText);
        while (matcher2.find()) {
            int years = Integer.parseInt(matcher2.group(1));
            maxYears = Math.max(maxYears, years);
        }

        // Pattern 3: Calculer à partir des dates (2018-2024 → 6 ans)
        Pattern datePattern = Pattern.compile("(\\d{4})\\s*[-–à]\\s*(\\d{4}|present|aujourd'hui)");
        Matcher dateMatcher = datePattern.matcher(lowerText);
        int currentYear = java.time.Year.now().getValue();
        
        while (dateMatcher.find()) {
            int startYear = Integer.parseInt(dateMatcher.group(1));
            String endStr = dateMatcher.group(2);
            int endYear = endStr.matches("\\d{4}") ? 
                          Integer.parseInt(endStr) : currentYear;
            
            int diff = endYear - startYear;
            if (diff > 0 && diff < 50) {
                maxYears = Math.max(maxYears, diff);
            }
        }

        log.info("Années d'expérience détectées: {}", maxYears);
        return maxYears;
    }

    /**
     * Calcule le score d'expérience par rapport aux exigences de l'offre
     */
    public double calculateExperienceScore(int candidateYears, int requiredYears) {
        if (requiredYears == 0) {
            return 100.0; // Pas d'exigence
        }

        if (candidateYears >= requiredYears) {
            return 100.0; // Expérience suffisante ou plus
        }

        // Score proportionnel
        return (double) candidateYears / requiredYears * 100;
    }

    /**
     * Détermine le niveau de séniorité
     */
    public String getSeniorityLevel(int years) {
        if (years == 0) return "JUNIOR";
        if (years <= 2) return "JUNIOR";
        if (years <= 5) return "INTERMEDIATE";
        if (years <= 10) return "SENIOR";
        return "EXPERT";
    }
}