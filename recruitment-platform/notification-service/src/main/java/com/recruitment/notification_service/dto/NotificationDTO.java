package com.recruitment.notification_service.dto;

import com.recruitment.notification_service.model.NotificationType;
import com.recruitment.notification_service.model.NotificationStatus;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationDTO {
    private String id;
    private String userId;
    private String email;
    private String subject;
    private String message;
    private NotificationType type;
    private NotificationStatus status;
    private LocalDateTime sentAt;
}