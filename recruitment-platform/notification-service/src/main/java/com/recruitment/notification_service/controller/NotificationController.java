package com.recruitment.notification_service.controller;

import com.recruitment.notification_service.dto.NotificationDTO;
import com.recruitment.notification_service.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notification Service", description = "Gestion des notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    @Operation(summary = "Envoyer un email")
    public ResponseEntity<NotificationDTO> sendEmail(
            @RequestParam String userId,
            @RequestParam String email,
            @RequestParam String subject,
            @RequestParam String message) {
        return ResponseEntity.ok(
            notificationService.sendEmail(userId, email, subject, message)
        );
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Notifications d'un utilisateur")
    public ResponseEntity<List<NotificationDTO>> getByUser(@PathVariable String userId) {
        return ResponseEntity.ok(notificationService.getByUserId(userId));
    }

    @GetMapping
    @Operation(summary = "Toutes les notifications")
    public ResponseEntity<List<NotificationDTO>> getAll() {
        return ResponseEntity.ok(notificationService.getAll());
    }
}