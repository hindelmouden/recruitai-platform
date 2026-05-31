package com.recruitment.analytics_service.controller;

import com.recruitment.analytics_service.dto.AnalyticsEventDTO;
import com.recruitment.analytics_service.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics Service")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @Operation(summary = "Dashboard statistiques")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(analyticsService.getDashboardStats());
    }

    @GetMapping("/events")
    @Operation(summary = "Tous les événements")
    public ResponseEntity<List<AnalyticsEventDTO>> getAllEvents() {
        return ResponseEntity.ok(analyticsService.getAllEvents());
    }

    @GetMapping("/events/type/{eventType}")
    @Operation(summary = "Événements par type")
    public ResponseEntity<List<AnalyticsEventDTO>> getByType(@PathVariable String eventType) {
        return ResponseEntity.ok(analyticsService.getEventsByType(eventType));
    }

    @PostMapping("/events")
    @Operation(summary = "Enregistrer un événement")
    public ResponseEntity<AnalyticsEventDTO> saveEvent(@RequestBody AnalyticsEventDTO dto) {
        return ResponseEntity.ok(analyticsService.saveEvent(dto));
    }
}