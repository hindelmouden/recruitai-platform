package com.recruitment.notification_service.service;

import com.recruitment.notification_service.dto.NotificationDTO;
import com.recruitment.notification_service.model.Notification;
import com.recruitment.notification_service.model.NotificationStatus;
import com.recruitment.notification_service.model.NotificationType;
import com.recruitment.notification_service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    public NotificationDTO sendEmail(String userId, String email,
                                      String subject, String message) {
        // 1. Sauvegarder en base
        Notification notification = Notification.builder()
                .userId(userId)
                .email(email)
                .subject(subject)
                .message(message)
                .type(NotificationType.EMAIL)
                .build();

        try {
            // 2. Envoyer l'email
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(email);
            mailMessage.setSubject(subject);
            mailMessage.setText(message);
            mailSender.send(mailMessage);

            notification.setStatus(NotificationStatus.SENT);
            log.info("Email sent to: {}", email);
        } catch (Exception e) {
            notification.setStatus(NotificationStatus.FAILED);
            log.error("Failed to send email to {}: {}", email, e.getMessage());
        }

        Notification saved = notificationRepository.save(notification);
        return toDTO(saved);
    }

    public List<NotificationDTO> getByUserId(String userId) {
        return notificationRepository.findByUserId(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<NotificationDTO> getAll() {
        return notificationRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private NotificationDTO toDTO(Notification n) {
        return NotificationDTO.builder()
                .id(n.getId())
                .userId(n.getUserId())
                .email(n.getEmail())
                .subject(n.getSubject())
                .message(n.getMessage())
                .type(n.getType())
                .status(n.getStatus())
                .sentAt(n.getSentAt())
                .build();
    }
}