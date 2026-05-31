package com.recruitment.notification_service.repository;

import com.recruitment.notification_service.model.Notification;
import com.recruitment.notification_service.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, String> {
    List<Notification> findByUserId(String userId);
    List<Notification> findByStatus(NotificationStatus status);
    List<Notification> findByEmail(String email);
}