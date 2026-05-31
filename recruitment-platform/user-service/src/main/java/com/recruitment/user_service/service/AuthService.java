package com.recruitment.user_service.service;

import com.recruitment.user_service.dto.RegisterRequest;
import com.recruitment.user_service.dto.VerifyOtpRequest;
import com.recruitment.user_service.model.Role;
import com.recruitment.user_service.model.User;
import com.recruitment.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;



@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final KeycloakService keycloakService;
    private final OtpService otpService;
    private final EmailService emailService; 


    /**
     * Vérifier l'OTP et activer le compte
     */
    @Transactional
    public Map<String, Object> verifyOtp(VerifyOtpRequest request) {
        log.info("Vérification OTP pour : {}", request.getEmail());
        
        boolean isValid = otpService.verifyOtp(request.getEmail(), request.getCode());
        
        if (!isValid) {
            throw new RuntimeException("Code OTP invalide ou expiré");
        }
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        // Activer dans Keycloak (tolérant aux erreurs)
        try {
            keycloakService.enableUser(user.getId());
            log.info("✅ Utilisateur activé dans Keycloak");
        } catch (Exception e) {
            log.warn("⚠️ Erreur activation Keycloak (continue malgré): {}", e.getMessage());
        }
        
        // Activer en BD (toujours)
        user.setActive(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("✅ Compte activé en BD : {}", user.getEmail());
        
        // Envoyer email de bienvenue (tolérant)
        try {
            emailService.sendWelcomeEmail(user.getEmail(), user.getFirstName());
        } catch (Exception e) {
            log.warn("Erreur email bienvenue: {}", e.getMessage());
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Compte activé avec succès ! Vous pouvez maintenant vous connecter.");
        
        return response;
    }
    
    /**
     * Renvoyer un OTP
     */
    @Transactional
    public Map<String, Object> register(RegisterRequest request) {
        log.info("Inscription en cours pour : {}", request.getEmail());
        
        // ⚠️ SÉCURITÉ : Seuls les CANDIDATS peuvent s'inscrire publiquement
        String requestedRole = request.getRole();
        if (requestedRole != null && !requestedRole.equals("CANDIDATE")) {
            log.warn("Tentative d'inscription avec rôle non autorisé : {}", requestedRole);
            throw new RuntimeException(
                "Seul le rôle CANDIDAT peut s'inscrire. " +
                "Pour les comptes recruteurs et administrateurs, contactez l'administration."
            );
        }
        
        // Forcer le rôle CANDIDATE (même si null)
        request.setRole("CANDIDATE");
        
        // Vérifier si email existe déjà
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Cet email est déjà utilisé. Si vous avez déjà un compte, veuillez vous connecter.");
        }
        
        String keycloakUserId = null;
        
        try {
            String username = request.getEmail().split("@")[0];
            keycloakUserId = keycloakService.createUser(
                username,
                request.getEmail(),
                request.getFirstName(),
                request.getLastName(),
                request.getPassword(),
                request.getRole() != null ? request.getRole() : "CANDIDATE"
            );
            
            User user = User.builder()
                    .id(keycloakUserId)
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .city(request.getCity())
                    .role(Role.valueOf(request.getRole() != null ? request.getRole() : "CANDIDATE"))
                    .active(false)
                    .createdAt(LocalDateTime.now())
                    .build();
            
            userRepository.save(user);
            log.info("Utilisateur créé en BD : {}", user.getId());
            
            // Générer OTP
            String otp = otpService.generateOtp(request.getEmail(), keycloakUserId);
            
            // 📧 ENVOYER L'EMAIL avec OTP
            try {
                emailService.sendOtpEmail(request.getEmail(), request.getFirstName(), otp);
                log.info("📧 Email OTP envoyé à : {}", request.getEmail());
            } catch (Exception e) {
                log.error("⚠️ Erreur envoi email (continue malgré): {}", e.getMessage());
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Inscription réussie. Vérifiez votre email pour activer votre compte.");
            response.put("email", request.getEmail());
            // ⚠️ En production, ne pas retourner l'OTP
            response.put("otp", otp); // Pour la démo seulement
            
            return response;
            
        } catch (Exception e) {
            log.error("Erreur inscription : {}", e.getMessage());
            
            if (keycloakUserId != null) {
                try {
                    keycloakService.deleteUser(keycloakUserId);
                } catch (Exception ex) {
                    log.error("Erreur rollback Keycloak: {}", ex.getMessage());
                }
            }
            
            throw new RuntimeException("Erreur lors de l'inscription : " + e.getMessage());
        }
    }
    
    @Transactional
    public Map<String, Object> resendOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        
        if (user.isActive()) {
            throw new RuntimeException("Ce compte est déjà activé");
        }
        
        String otp = otpService.generateOtp(email, user.getId());
        
        // 📧 Renvoyer l'email
        try {
            emailService.sendOtpEmail(email, user.getFirstName(), otp);
        } catch (Exception e) {
            log.error("Erreur envoi email: {}", e.getMessage());
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Nouveau code OTP envoyé par email");
        response.put("otp", otp); // Pour démo
        
        return response;
    }
}