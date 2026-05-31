package com.recruitment.chatbot_service.controller;

import com.recruitment.chatbot_service.dto.ChatMessageDTO;
import com.recruitment.chatbot_service.dto.ChatRequestDTO;
import com.recruitment.chatbot_service.service.ChatbotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/chatbot")
@RequiredArgsConstructor
@Tag(name = "Chatbot Service")
public class ChatbotController {

    private final ChatbotService chatbotService;

    @PostMapping("/chat")
    @Operation(summary = "Envoyer un message au chatbot")
    public ResponseEntity<ChatMessageDTO> chat(@RequestBody ChatRequestDTO request) {
        return ResponseEntity.ok(chatbotService.chat(request));
    }

    @GetMapping("/session/{sessionId}")
    @Operation(summary = "Historique d'une session")
    public ResponseEntity<List<ChatMessageDTO>> getSession(@PathVariable String sessionId) {
        return ResponseEntity.ok(chatbotService.getSessionHistory(sessionId));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Historique d'un utilisateur")
    public ResponseEntity<List<ChatMessageDTO>> getUserHistory(@PathVariable String userId) {
        return ResponseEntity.ok(chatbotService.getUserHistory(userId));
    }
}