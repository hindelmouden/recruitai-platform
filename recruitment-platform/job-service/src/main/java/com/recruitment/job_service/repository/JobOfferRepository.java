package com.recruitment.job_service.repository;

import com.recruitment.job_service.model.JobOffer;
import com.recruitment.job_service.model.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface JobOfferRepository extends JpaRepository<JobOffer, String> {
    List<JobOffer> findByStatus(JobStatus status);
    List<JobOffer> findByRecruiterId(String recruiterId);
    
    @Query("SELECT j FROM JobOffer j WHERE " +
           "LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<JobOffer> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT j FROM JobOffer j JOIN j.requiredSkills s WHERE LOWER(s) LIKE LOWER(CONCAT('%', :skill, '%'))")
    List<JobOffer> findBySkill(@Param("skill") String skill);
    
    
    
    List<JobOffer> findByRecruiterIdOrderByCreatedAtDesc(String recruiterId);
}

