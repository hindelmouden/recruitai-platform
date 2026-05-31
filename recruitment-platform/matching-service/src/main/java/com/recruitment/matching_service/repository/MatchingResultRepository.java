package com.recruitment.matching_service.repository;

import com.recruitment.matching_service.model.MatchingResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.List;

public interface MatchingResultRepository extends JpaRepository<MatchingResult, String> {
    List<MatchingResult> findByCvId(String cvId);
    List<MatchingResult> findByJobId(String jobId);
    List<MatchingResult> findByUserId(String userId);
    List<MatchingResult> findByJobIdOrderByScoreDesc(String jobId);
    List<MatchingResult> findByUserIdOrderByCalculatedAtDesc(String userId); 
    Optional<MatchingResult> findByUserIdAndJobId(String userId, String jobId);
    List<MatchingResult> findByRecruiterIdOrderByCalculatedAtDesc(String recruiterId);
}