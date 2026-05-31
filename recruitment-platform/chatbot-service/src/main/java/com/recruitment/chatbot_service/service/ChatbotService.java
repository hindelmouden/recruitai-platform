package com.recruitment.chatbot_service.service;

import com.recruitment.chatbot_service.dto.ChatMessageDTO;
import com.recruitment.chatbot_service.dto.ChatRequestDTO;
import com.recruitment.chatbot_service.model.ChatMessage;
import com.recruitment.chatbot_service.model.MessageRole;
import com.recruitment.chatbot_service.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatbotService {

    private final ChatMessageRepository chatMessageRepository;
    private final OllamaService ollamaService;  

    public ChatMessageDTO chat(ChatRequestDTO request) {
        log.info("📨 Message reçu de {}: {}", request.getUserId(), request.getMessage());
        
        // 1. Sauvegarder message utilisateur
        ChatMessage userMessage = ChatMessage.builder()
                .userId(request.getUserId())
                .sessionId(request.getSessionId())
                .role(MessageRole.USER)
                .content(request.getMessage())
                .build();
        chatMessageRepository.save(userMessage);

        // 2. Générer la réponse (Ollama + fallback)
        String response = generateResponse(request);

        // 3. Sauvegarder la réponse
        ChatMessage assistantMessage = ChatMessage.builder()
                .userId(request.getUserId())
                .sessionId(request.getSessionId())
                .role(MessageRole.ASSISTANT)
                .content(response)
                .build();
        ChatMessage saved = chatMessageRepository.save(assistantMessage);

        return toDTO(saved);
    }
    private String generateResponse(ChatRequestDTO request) {
        String message = request.getMessage().toLowerCase().trim();
        String cvText = request.getCvText() != null ? request.getCvText() : "";

        // ⚡ Réponses INSTANTANÉES UNIQUEMENT pour vraies salutations exactes
        if (message.equals("bonjour") || message.equals("salut") || 
            message.equals("hello") || message.equals("hi") || message.equals("coucou")) {
            return getGreetingResponse();
        }
        
        if (message.equals("merci") || message.equals("thanks") || message.equals("thank you")) {
            return "Avec plaisir ! 😊 N'hésitez pas si vous avez d'autres questions !";
        }
        
        if (message.equals("au revoir") || message.equals("bye") || message.equals("a bientot")) {
            return "À bientôt ! 👋 Bonne chance dans votre recherche d'emploi ! 🚀";
        }
        
        if (message.equals("aide") || message.equals("help")) {
            return getHelpResponse();
        }

        // 🤖 Pour TOUT le reste : utiliser Ollama avec l'historique
        log.info("🤖 Tentative d'utilisation d'Ollama avec mémoire conversationnelle...");
        
        // Récupérer l'historique de cette session
        List<Map<String, String>> conversationHistory = getConversationHistory(request.getSessionId());
        
        String ollamaResponse = ollamaService.askOllama(message, cvText, conversationHistory);

        if (ollamaResponse != null && !ollamaResponse.isEmpty()) {
            log.info("✅ Réponse Ollama obtenue");
            return ollamaResponse;
        }

        // 🔄 Fallback
        log.warn("⚠️ Ollama indisponible, fallback");
        return getFallbackResponse(message, cvText);
    }

    /**
     * 📚 Récupère l'historique de la conversation pour le contexte
     */
    private List<Map<String, String>> getConversationHistory(String sessionId) {
        List<ChatMessage> messages = chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
        
        List<Map<String, String>> history = new ArrayList<>();
        for (ChatMessage msg : messages) {
            Map<String, String> m = new HashMap<>();
            m.put("role", msg.getRole() == MessageRole.USER ? "user" : "assistant");
            m.put("content", msg.getContent());
            history.add(m);
        }
        
        return history;
    }

    private String getGreetingResponse() {
        return "Bonjour ! 👋 Je suis votre assistant RecruitAI.\n\n" +
               "Je peux vous aider à :\n" +
               "📄 Optimiser votre CV\n" +
               "💼 Trouver des offres adaptées\n" +
               "📝 Préparer vos entretiens\n" +
               "💰 Comprendre les salaires\n\n" +
               "💡 **Posez-moi vos questions** sur votre carrière !";
    }


    private String getHelpResponse() {
        return "🤖 **Comment je peux vous aider**\n\n" +
               "Je suis un assistant IA spécialisé dans le recrutement. Posez-moi vos questions, par exemple :\n\n" +
               "📄 \"Comment améliorer mon CV ?\"\n" +
               "💼 \"Quelles compétences pour devenir Full Stack ?\"\n" +
               "📝 \"Comment préparer un entretien technique ?\"\n" +
               "💰 \"Quel salaire pour un dev Java au Maroc ?\"\n" +
               "🎓 \"Faut-il faire un master en informatique ?\"\n" +
               "🚀 \"Comment évoluer de Junior à Senior ?\"\n\n" +
               "**Soyez naturel, posez vos questions comme à un coach !** 😊";
    }

    /**
     * Réponses de fallback basées sur mots-clés (si Ollama down)
     */
    private String getFallbackResponse(String message, String cvText) {
        // Analyse du CV
        if (containsAny(message, "analyse", "analyser", "mon cv", "cv", "profil")) {
            return analyzeCv(cvText);
        }
        
        if (containsAny(message, "offre", "emploi", "job", "poste")) {
            return "💼 **Recommandations d'offres**\n\n" +
                   "🎯 Allez dans **'Offres'** pour voir toutes les offres avec leur score IA personnalisé !\n\n" +
                   "💡 Conseils :\n" +
                   "• Filtrez par score ≥ 60%\n" +
                   "• Privilégiez les offres avec un score ≥ 80%\n" +
                   "• Améliorez les compétences manquantes";
        }
        
        if (containsAny(message, "améliorer", "optimiser", "conseil")) {
            return getCvImprovementTips();
        }
        
        if (containsAny(message, "entretien", "interview", "préparer")) {
            return getInterviewTips();
        }
        
        if (containsAny(message, "salaire", "rémunération")) {
            return getSalaryInfo();
        }
        
        if (containsAny(message, "compétence", "competence", "skill", "techno")) {
            return getSkillsAdvice();
        }

        // Réponse par défaut
        return "🤖 Je suis votre assistant RecruitAI !\n\n" +
               "Reformulez votre question ou essayez :\n\n" +
               "📄 \"Comment améliorer mon CV ?\"\n" +
               "💼 \"Recommander des offres\"\n" +
               "📝 \"Préparer un entretien\"\n" +
               "💰 \"Salaires au Maroc\"\n" +
               "✨ \"Conseils compétences\"\n\n" +
               "Ou tapez **'aide'** pour voir mes capacités !";
    }

    /**
     * Analyse intelligente du CV
     */
    private String analyzeCv(String cvText) {
        if (cvText == null || cvText.trim().isEmpty()) {
            return "❌ Je n'ai pas trouvé votre CV !\n\nUploadez-le dans la section **'Mon CV'** pour que je puisse l'analyser.";
        }

        StringBuilder analysis = new StringBuilder();
        analysis.append("📄 **Analyse de votre CV**\n\n");

        List<String> detectedSkills = detectSkills(cvText);
        
        analysis.append("🎯 **Compétences détectées (").append(detectedSkills.size()).append(")** :\n");
        if (detectedSkills.isEmpty()) {
            analysis.append("⚠️ Aucune compétence technique détectée. Ajoutez des mots-clés !\n\n");
        } else {
            analysis.append(String.join(", ", detectedSkills.stream().limit(15).collect(Collectors.toList())));
            analysis.append("\n\n");
        }

        int wordCount = cvText.split("\\s+").length;
        analysis.append("📊 **Longueur** : ").append(wordCount).append(" mots\n");
        if (wordCount < 200) {
            analysis.append("⚠️ Trop court. Ajoutez des détails.\n\n");
        } else if (wordCount > 1500) {
            analysis.append("⚠️ Trop long. Condensez.\n\n");
        } else {
            analysis.append("✅ Bonne longueur.\n\n");
        }

        analysis.append("🚀 **Score global** : ");
        if (detectedSkills.size() >= 8) analysis.append("Excellent ! ⭐⭐⭐⭐⭐");
        else if (detectedSkills.size() >= 5) analysis.append("Bon profil ⭐⭐⭐⭐");
        else analysis.append("À améliorer ⭐⭐⭐");

        return analysis.toString();
    }

    private String getCvImprovementTips() {
        return "✨ **Comment améliorer votre profil**\n\n" +
               "🎯 **1. Optimisez votre CV** :\n" +
               "• Utilisez des verbes d'action (Développé, Géré...)\n" +
               "• Quantifiez vos résultats (réduit de 30%...)\n" +
               "• Adaptez à chaque offre\n\n" +
               "💼 **2. Compétences tech** :\n" +
               "• Java, Spring, Docker, Kubernetes\n" +
               "• Angular, React, Vue.js\n" +
               "• AWS, Azure, GCP\n\n" +
               "🏆 **3. Soft skills** :\n" +
               "• Travail en équipe\n" +
               "• Communication\n" +
               "• Méthodes Agile/Scrum";
    }

    private String getInterviewTips() {
        return "📝 **Préparation aux entretiens**\n\n" +
               "💡 **Conseils généraux** :\n" +
               "• ⏰ Arrivez 10 min en avance\n" +
               "• 👔 Tenue professionnelle\n" +
               "• 📚 Renseignez-vous sur l'entreprise\n" +
               "• 🤝 Préparez des questions à poser\n\n" +
               "🌟 **Méthode STAR** :\n" +
               "• **S**ituation : Décrivez le contexte\n" +
               "• **T**âche : Quel était votre rôle ?\n" +
               "• **A**ction : Qu'avez-vous fait ?\n" +
               "• **R**ésultat : Quel impact ?";
    }
    
    private String getSalaryInfo() {
        return "💰 **Salaires développeurs au Maroc**\n\n" +
               "🟢 **Junior (0-2 ans)** : 8 000 - 12 000 MAD\n" +
               "🟡 **Intermédiaire (2-5 ans)** : 12 000 - 18 000 MAD\n" +
               "🟠 **Senior (5+ ans)** : 18 000 - 30 000 MAD\n" +
               "🔴 **Tech Lead/Architecte** : 25 000 - 45 000 MAD\n\n" +
               "💡 Négociez aussi les avantages : télétravail, formations, etc.";
    }
    
    private String getSkillsAdvice() {
        return "✨ **Compétences les plus demandées en 2026**\n\n" +
               "🔥 **Backend** : Java/Spring, Python/Django, Node.js\n" +
               "🎨 **Frontend** : Angular, React, TypeScript\n" +
               "☁️ **DevOps** : Docker, Kubernetes, AWS\n" +
               "🗄️ **BD** : PostgreSQL, MongoDB, Redis\n\n" +
               "💡 Choisissez 2-3 technos et maîtrisez-les en profondeur !";
    }

    /**
     * Détecte les compétences dans le CV
     */
    private List<String> detectSkills(String cvText) {
        String[] skills = {
            "Java", "Spring", "Spring Boot", "Angular", "React", "Vue.js",
            "Python", "JavaScript", "TypeScript", "Node.js", "Express",
            "PostgreSQL", "MySQL", "MongoDB", "Redis", "SQL", "NoSQL",
            "Docker", "Kubernetes", "AWS", "Azure", "GCP", "Jenkins",
            "Git", "GitHub", "GitLab", "Maven", "Gradle", "Kafka",
            "REST", "GraphQL", "Microservices", "JPA", "Hibernate",
            "HTML", "CSS", "Sass", "Bootstrap", "Tailwind",
            "Linux", "Bash", "Agile", "Scrum", "DevOps", "CI/CD"
        };

        List<String> detected = new ArrayList<>();
        String lowerCv = cvText.toLowerCase();
        
        for (String skill : skills) {
            if (lowerCv.contains(skill.toLowerCase())) {
                detected.add(skill);
            }
        }
        
        return detected;
    }

    private boolean containsAny(String message, String... keywords) {
        for (String keyword : keywords) {
            if (message.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    public List<ChatMessageDTO> getSessionHistory(String sessionId) {
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<ChatMessageDTO> getUserHistory(String userId) {
        return chatMessageRepository.findByUserId(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    private ChatMessageDTO toDTO(ChatMessage m) {
        return ChatMessageDTO.builder()
                .id(m.getId()).userId(m.getUserId())
                .sessionId(m.getSessionId()).role(m.getRole())
                .content(m.getContent()).createdAt(m.getCreatedAt())
                .build();
    }
}