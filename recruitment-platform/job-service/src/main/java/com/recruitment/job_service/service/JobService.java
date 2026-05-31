package com.recruitment.job_service.service;

import com.recruitment.job_service.dto.JobOfferDTO;
import com.recruitment.job_service.kafka.JobEventProducer;
import com.recruitment.job_service.model.JobOffer;
import com.recruitment.job_service.model.JobStatus;
import com.recruitment.job_service.repository.JobOfferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.HashMap;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {

    private final JobOfferRepository jobOfferRepository;
    private final JobEventProducer jobEventProducer;

    public JobOfferDTO createJob(JobOfferDTO dto) {
        JobOffer job = JobOffer.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .requiredSkills(dto.getRequiredSkills())
                .location(dto.getLocation())
                .contractType(dto.getContractType())
                .salaryRange(dto.getSalaryRange())
                .recruiterId(dto.getRecruiterId())
                .build();
        JobOffer saved = jobOfferRepository.save(job);
        log.info("Job created: {}", saved.getId());
        return toDTO(saved);
    }

    public JobOfferDTO publishJob(String jobId) {
        JobOffer job = jobOfferRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found: " + jobId));
        job.setStatus(JobStatus.PUBLISHED);
        JobOffer saved = jobOfferRepository.save(job);
        jobEventProducer.sendJobPublishedEvent(saved);
        return toDTO(saved);
    }

    public JobOfferDTO closeJob(String jobId) {
        JobOffer job = jobOfferRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found: " + jobId));
        job.setStatus(JobStatus.CLOSED);
        JobOffer saved = jobOfferRepository.save(job);
        jobEventProducer.sendJobClosedEvent(saved);
        return toDTO(saved);
    }

    public List<JobOfferDTO> getAllPublishedJobs() {
        return jobOfferRepository.findByStatus(JobStatus.PUBLISHED)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<JobOfferDTO> getJobsByRecruiter(String recruiterId) {
        return jobOfferRepository.findByRecruiterId(recruiterId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<JobOfferDTO> searchJobs(String keyword) {
        return jobOfferRepository.searchByKeyword(keyword)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private JobOfferDTO toDTO(JobOffer job) {
        return JobOfferDTO.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .requiredSkills(job.getRequiredSkills())
                .location(job.getLocation())
                .contractType(job.getContractType())
                .salaryRange(job.getSalaryRange())
                .recruiterId(job.getRecruiterId())
                .status(job.getStatus())
                .createdAt(job.getCreatedAt())
                .build();
    }
    
    public JobOfferDTO updateJob(String id, JobOfferDTO jobDTO) {
        JobOffer job = jobOfferRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Offre introuvable"));
        
        // Ne pas modifier l'ID, recruiterId, createdAt
        if (jobDTO.getTitle() != null) job.setTitle(jobDTO.getTitle());
        if (jobDTO.getDescription() != null) job.setDescription(jobDTO.getDescription());
        if (jobDTO.getRequiredSkills() != null) job.setRequiredSkills(jobDTO.getRequiredSkills());
        if (jobDTO.getLocation() != null) job.setLocation(jobDTO.getLocation());
        if (jobDTO.getContractType() != null) job.setContractType(jobDTO.getContractType());
        if (jobDTO.getSalaryRange() != null) job.setSalaryRange(jobDTO.getSalaryRange());
        
        JobOffer saved = jobOfferRepository.save(job);
        log.info("Offre mise à jour: {}", saved.getId());
        
        return toDTO(saved);
    }
    
    public JobOfferDTO getJobById(String id) {
        JobOffer job = jobOfferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Offre introuvable: " + id));
        return toDTO(job);
    }
    
    public Map<String, Object> getGlobalStats() {
        Map<String, Object> stats = new HashMap<>();
        List<JobOffer> allJobs = jobOfferRepository.findAll();
        
        stats.put("totalJobs", allJobs.size());
        stats.put("publishedJobs", allJobs.stream().filter(j -> j.getStatus() == JobStatus.PUBLISHED).count());
        stats.put("draftJobs", allJobs.stream().filter(j -> j.getStatus() == JobStatus.DRAFT).count());
        stats.put("closedJobs", allJobs.stream().filter(j -> j.getStatus() == JobStatus.CLOSED).count());
        
        // Dernières offres (top 5)
        List<JobOfferDTO> recentJobs = allJobs.stream()
            .sorted((a, b) -> {
                if (a.getCreatedAt() == null) return 1;
                if (b.getCreatedAt() == null) return -1;
                return b.getCreatedAt().compareTo(a.getCreatedAt());
            })
            .limit(5)
            .map(this::toDTO)
            .collect(Collectors.toList());
        stats.put("recentJobs", recentJobs);
        
        return stats;
    }
}