package com.recruitment.chatbot_service.repository;

import com.recruitment.chatbot_service.model.ChatMessage;
import com.recruitment.chatbot_service.model.MessageRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {
    List<ChatMessage> findBySessionIdOrderByCreatedAtAsc(String sessionId);
    List<ChatMessage> findByUserId(String userId);
    List<ChatMessage> findByUserIdAndRole(String userId, MessageRole role);
}