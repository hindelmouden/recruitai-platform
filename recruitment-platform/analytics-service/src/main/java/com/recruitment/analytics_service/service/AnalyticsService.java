package com.recruitment.analytics_service.service;

import com.recruitment.analytics_service.dto.AnalyticsEventDTO;
import com.recruitment.analytics_service.model.AnalyticsEvent;
import com.recruitment.analytics_service.repository.AnalyticsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;

    public AnalyticsEventDTO saveEvent(AnalyticsEventDTO dto) {
        AnalyticsEvent event = AnalyticsEvent.builder()
                .eventType(dto.getEventType())
                .userId(dto.getUserId())
                .jobId(dto.getJobId())
                .cvId(dto.getCvId())
                .matchingScore(dto.getMatchingScore())
                .metadata(dto.getMetadata())
                .build();
        return toDTO(analyticsRepository.save(event));
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEvents", analyticsRepository.count());
        stats.put("averageMatchingScore", analyticsRepository.getAverageMatchingScore());
        List<Object[]> eventCounts = analyticsRepository.countByEventType();
        Map<String, Long> eventMap = new HashMap<>();
        for (Object[] row : eventCounts) {
            eventMap.put((String) row[0], (Long) row[1]);
        }
        stats.put("eventsByType", eventMap);
        List<Object[]> topJobs = analyticsRepository.getTopJobs();
        List<Map<String, Object>> topJobsList = new ArrayList<>();
        for (Object[] row : topJobs) {
            Map<String, Object> job = new HashMap<>();
            job.put("jobId", row[0]);
            job.put("count", row[1]);
            topJobsList.add(job);
        }
        stats.put("topJobs", topJobsList);
        return stats;
    }

    public List<AnalyticsEventDTO> getAllEvents() {
        return analyticsRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<AnalyticsEventDTO> getEventsByType(String eventType) {
        return analyticsRepository.findByEventType(eventType)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private AnalyticsEventDTO toDTO(AnalyticsEvent e) {
        return AnalyticsEventDTO.builder()
                .id(e.getId()).eventType(e.getEventType())
                .userId(e.getUserId()).jobId(e.getJobId())
                .cvId(e.getCvId()).matchingScore(e.getMatchingScore())
                .metadata(e.getMetadata()).createdAt(e.getCreatedAt())
                .build();
    }
}