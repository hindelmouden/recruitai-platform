package com.recruitment.chatbot_service.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChatRequestDTO {
    private String userId;
    private String sessionId;
    private String message;
    private String cvText;
}