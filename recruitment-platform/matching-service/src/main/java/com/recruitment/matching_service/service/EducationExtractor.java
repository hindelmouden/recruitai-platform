package com.recruitment.matching_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EducationExtractor {

    /**
     * Détecte le niveau de formation le plus élevé dans le CV
     */
    public String detectEducationLevel(String cvText) {
        if (cvText == null || cvText.isEmpty()) {
            return "UNKNOWN";
        }

        String lowerText = cvText.toLowerCase();

        // Doctorat / PhD
        if (containsAny(lowerText, "doctorat", "phd", "ph.d", "doctorate", "doctoral")) {
            return "PHD";
        }

        // Master / Bac+5 / Ingénieur
        if (containsAny(lowerText, "master", "bac+5", "bac +5", "ingénieur", "engineer",
                        "ingenierie", "msc", "m.sc", "magistère", "dea", "dess")) {
            return "MASTER";
        }

        // Licence / Bac+3
        if (containsAny(lowerText, "licence", "bachelor", "bac+3", "bac +3", "bsc", "b.sc")) {
            return "BACHELOR";
        }

        // BTS / DUT / Bac+2
        if (containsAny(lowerText, "bts", "dut", "bac+2", "bac +2", "deust")) {
            return "TECHNICAL";
        }

        // Baccalauréat
        if (containsAny(lowerText, "baccalauréat", "baccalaureat", "high school")) {
            return "HIGH_SCHOOL";
        }

        return "UNKNOWN";
    }

    /**
     * Calcule un score de formation (sur 100)
     */
    public double calculateEducationScore(String educationLevel) {
        return switch (educationLevel) {
            case "PHD" -> 100.0;
            case "MASTER" -> 90.0;
            case "BACHELOR" -> 70.0;
            case "TECHNICAL" -> 50.0;
            case "HIGH_SCHOOL" -> 30.0;
            default -> 50.0;
        };
    }

    /**
     * Retourne le nom convivial du niveau
     */
    public String getEducationDisplayName(String level) {
        return switch (level) {
            case "PHD" -> "Doctorat";
            case "MASTER" -> "Master / Ingénieur (Bac+5)";
            case "BACHELOR" -> "Licence (Bac+3)";
            case "TECHNICAL" -> "BTS / DUT (Bac+2)";
            case "HIGH_SCHOOL" -> "Baccalauréat";
            default -> "Niveau non détecté";
        };
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) return true;
        }
        return false;
    }
}