package com.recruitment.matching_service.controller;

import com.recruitment.matching_service.dto.ApplicationRequest;
import com.recruitment.matching_service.dto.MatchingResultDTO;
import com.recruitment.matching_service.service.MatchingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matching")
@RequiredArgsConstructor
@Tag(name = "Matching Service")
public class MatchingController {

    private final MatchingService matchingService;

    @PostMapping("/calculate")
    @Operation(summary = "Calculer le score de matching CV/Offre")
    public ResponseEntity<MatchingResultDTO> calculateMatching(
            @RequestBody ApplicationRequest request) {
        
        MatchingResultDTO result = matchingService.matchCVWithJob(
            request.getCvText(), 
            request.getRequiredSkills()
        );
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/job/{jobId}")
    @Operation(summary = "Récupérer les matchings pour une offre")
    public ResponseEntity<List<MatchingResultDTO>> getMatchingsByJob(
            @PathVariable String jobId) {
        return ResponseEntity.ok(matchingService.getResultsByJob(jobId));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Récupérer les matchings pour un utilisateur")
    public ResponseEntity<List<MatchingResultDTO>> getMatchingsByUser(
            @PathVariable String userId) {
        return ResponseEntity.ok(matchingService.getResultsByUser(userId));
    }
    
    @PostMapping("/apply")
    @Operation(summary = "Postuler à une offre")
    public ResponseEntity<MatchingResultDTO> applyToJob(
            @RequestBody ApplicationRequest request) {
        MatchingResultDTO result = matchingService.applyToJob(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/applications/user/{userId}")
    @Operation(summary = "Récupérer mes candidatures")
    public ResponseEntity<List<MatchingResultDTO>> getMyApplications(
            @PathVariable String userId) {
        return ResponseEntity.ok(matchingService.getResultsByUser(userId));
    }
    
    @PutMapping("/applications/{id}/status")
    @Operation(summary = "Changer le statut d'une candidature")
    public ResponseEntity<MatchingResultDTO> updateApplicationStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        String newStatus = body.get("status");
        return ResponseEntity.ok(matchingService.updateApplicationStatus(id, newStatus));
    }
    
    @GetMapping("/stats/recruiter/{recruiterId}")
    @Operation(summary = "Stats du recruteur pour le dashboard")
    public ResponseEntity<Map<String, Object>> getRecruiterStats(
            @PathVariable String recruiterId) {
        return ResponseEntity.ok(matchingService.getRecruiterStats(recruiterId));
    }
    
    
    @GetMapping("/stats/global")
    @Operation(summary = "Statistiques globales des candidatures")
    public ResponseEntity<Map<String, Object>> getGlobalApplicationStats() {
        return ResponseEntity.ok(matchingService.getGlobalApplicationStats());
    }
}