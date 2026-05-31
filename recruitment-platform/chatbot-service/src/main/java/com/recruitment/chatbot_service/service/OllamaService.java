package com.recruitment.chatbot_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class OllamaService {

    @Value("${ollama.api.url:http://localhost:11434}")
    private String ollamaUrl;

    @Value("${ollama.api.model:mistral}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    public String askOllama(String question, String cvText, List<Map<String, String>> conversationHistory) {
        try {
            String url = ollamaUrl + "/api/chat";  // ⭐ Changé de /generate à /chat
            
            // Construire les messages avec l'historique
            java.util.List<Map<String, String>> messages = new java.util.ArrayList<>();
            
            // Message système avec contexte CV
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", buildSystemPrompt(cvText));
            messages.add(systemMsg);
            
            // Ajouter l'historique (max 10 derniers messages pour pas surcharger)
            if (conversationHistory != null && !conversationHistory.isEmpty()) {
                int start = Math.max(0, conversationHistory.size() - 10);
                for (int i = start; i < conversationHistory.size(); i++) {
                    messages.add(conversationHistory.get(i));
                }
            }
            
            // Ajouter la question actuelle
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", question);
            messages.add(userMsg);

            // Préparer la requête
            Map<String, Object> request = new HashMap<>();
            request.put("model", model);
            request.put("messages", messages);
            request.put("stream", false);

            Map<String, Object> options = new HashMap<>();
            options.put("temperature", 0.7);
            options.put("num_predict", 500);
            options.put("top_p", 0.9);
            request.put("options", options);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            log.info("📤 Envoi à Ollama (avec {} messages d'historique): {}", 
                conversationHistory != null ? conversationHistory.size() : 0, question);
            long start = System.currentTimeMillis();

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            long duration = (System.currentTimeMillis() - start) / 1000;
            log.info("⏱️ Réponse Ollama en {}s", duration);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                Map<String, String> messageObj = (Map<String, String>) body.get("message");
                if (messageObj != null) {
                    String answer = messageObj.get("content");
                    if (answer != null && !answer.isEmpty()) {
                        return answer.trim();
                    }
                }
            }
            return null;
        } catch (Exception e) {
            log.error("❌ Erreur Ollama: {}", e.getMessage());
            return null;
        }
    }

    // ⭐ Surcharge pour compatibilité (sans historique)
    public String askOllama(String question, String cvText) {
        return askOllama(question, cvText, null);
    }

    public boolean isOllamaAvailable() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(ollamaUrl + "/", String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }

    private String buildSystemPrompt(String cvText) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Tu es un assistant IA expert en recrutement et carrière, intégré dans RecruitAI.\n\n");
        prompt.append("RÈGLES STRICTES:\n");
        prompt.append("- Réponds TOUJOURS en français\n");
        prompt.append("- Sois CONCRET et PRATIQUE (pas générique)\n");
        prompt.append("- Donne des exemples SPÉCIFIQUES (technologies, salaires, etc.)\n");
        prompt.append("- Utilise le contexte de la conversation\n");
        prompt.append("- Maximum 200 mots\n");
        prompt.append("- Utilise des listes à puces pour structurer\n");
        prompt.append("- Si l'utilisateur dit juste 'ok' ou 'd'accord', continue la discussion précédente\n");
        prompt.append("- Adapte au profil de l'utilisateur (CV ci-dessous)\n");
        prompt.append("- Contexte : marché du travail au Maroc\n\n");

        if (cvText != null && !cvText.trim().isEmpty() && cvText.length() > 50) {
            prompt.append("CV DE L'UTILISATEUR (à utiliser pour personnaliser tes réponses):\n");
            prompt.append("---DEBUT CV---\n");
            prompt.append(cvText.substring(0, Math.min(800, cvText.length())));
            prompt.append("\n---FIN CV---\n\n");
            prompt.append("IMPORTANT: Adapte tes conseils au profil ci-dessus !\n\n");
        }

        prompt.append("EXEMPLES DE BONNES RÉPONSES:\n");
        prompt.append("- Pour 'préparer entretien Java': donne des questions techniques précises (Spring, JPA, etc.)\n");
        prompt.append("- Pour 'salaire': donne des fourchettes en MAD pour le Maroc\n");
        prompt.append("- Pour 'améliorer CV': donne des actions concrètes\n");

        return prompt.toString();
    }

}