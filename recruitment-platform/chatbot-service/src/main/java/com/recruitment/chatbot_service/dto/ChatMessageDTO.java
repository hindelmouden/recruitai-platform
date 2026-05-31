package com.recruitment.chatbot_service.dto;

import com.recruitment.chatbot_service.model.MessageRole;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChatMessageDTO {
    private String id;
    private String userId;
    private String sessionId;
    private MessageRole role;
    private String content;
    private LocalDateTime createdAt;
}