package com.recruitment.analytics_service.repository;

import com.recruitment.analytics_service.model.AnalyticsEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Map;

public interface AnalyticsRepository extends JpaRepository<AnalyticsEvent, String> {
    List<AnalyticsEvent> findByEventType(String eventType);
    List<AnalyticsEvent> findByUserId(String userId);
    List<AnalyticsEvent> findByJobId(String jobId);

    @Query("SELECT a.eventType, COUNT(a) FROM AnalyticsEvent a GROUP BY a.eventType")
    List<Object[]> countByEventType();

    @Query("SELECT AVG(a.matchingScore) FROM AnalyticsEvent a WHERE a.matchingScore IS NOT NULL")
    Double getAverageMatchingScore();

    @Query("SELECT a.jobId, COUNT(a) FROM AnalyticsEvent a WHERE a.jobId IS NOT NULL GROUP BY a.jobId ORDER BY COUNT(a) DESC")
    List<Object[]> getTopJobs();
}