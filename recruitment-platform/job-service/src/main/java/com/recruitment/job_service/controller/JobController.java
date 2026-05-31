package com.recruitment.job_service.controller;

import com.recruitment.job_service.dto.JobOfferDTO;
import com.recruitment.job_service.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Tag(name = "Job Service", description = "Gestion des offres d'emploi")
public class JobController {

    private final JobService jobService;

    @PostMapping
    @Operation(summary = "Créer une offre d'emploi")
    public ResponseEntity<JobOfferDTO> createJob(@RequestBody JobOfferDTO dto) {
        return ResponseEntity.ok(jobService.createJob(dto));
    }

    @PutMapping("/{jobId}/publish")
    @Operation(summary = "Publier une offre d'emploi")
    public ResponseEntity<JobOfferDTO> publishJob(@PathVariable String jobId) {
        return ResponseEntity.ok(jobService.publishJob(jobId));
    }

    @PutMapping("/{jobId}/close")
    @Operation(summary = "Fermer une offre d'emploi")
    public ResponseEntity<JobOfferDTO> closeJob(@PathVariable String jobId) {
        return ResponseEntity.ok(jobService.closeJob(jobId));
    }

    @GetMapping("/published")
    @Operation(summary = "Lister toutes les offres publiées")
    public ResponseEntity<List<JobOfferDTO>> getAllPublished() {
        return ResponseEntity.ok(jobService.getAllPublishedJobs());
    }

    @GetMapping("/recruiter/{recruiterId}")
    @Operation(summary = "Offres d'un recruteur")
    public ResponseEntity<List<JobOfferDTO>> getByRecruiter(@PathVariable String recruiterId) {
        return ResponseEntity.ok(jobService.getJobsByRecruiter(recruiterId));
    }

    @GetMapping("/search")
    @Operation(summary = "Rechercher des offres par mot-clé")
    public ResponseEntity<List<JobOfferDTO>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(jobService.searchJobs(keyword));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Modifier une offre")
    public ResponseEntity<JobOfferDTO> updateJob(
            @PathVariable String id,
            @RequestBody JobOfferDTO jobDTO) {
        return ResponseEntity.ok(jobService.updateJob(id, jobDTO));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une offre par ID")
    public ResponseEntity<JobOfferDTO> getJobById(@PathVariable String id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }
    
    @GetMapping("/stats/global")
    @Operation(summary = "Statistiques globales des offres")
    public ResponseEntity<Map<String, Object>> getGlobalStats() {
        return ResponseEntity.ok(jobService.getGlobalStats());
    }
}