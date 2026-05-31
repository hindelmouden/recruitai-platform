package com.recruitment.user_service.service;

import com.recruitment.user_service.model.OtpCode;
import com.recruitment.user_service.repository.OtpCodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpCodeRepository otpRepository;
    
    private static final int OTP_LENGTH = 6;
    private static final int OTP_VALIDITY_MINUTES = 10;

    /**
     * Générer un OTP de 6 chiffres
     */
    public String generateOtp(String email, String userId) {
        // Générer 6 chiffres
        Random random = new Random();
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(random.nextInt(10));
        }
        String code = otp.toString();
        
        // Sauvegarder en BD
        OtpCode otpCode = OtpCode.builder()
                .email(email)
                .code(code)
                .userId(userId)
                .expiresAt(LocalDateTime.now().plusMinutes(OTP_VALIDITY_MINUTES))
                .used(false)
                .build();
        
        otpRepository.save(otpCode);
        
        log.info("==========================================");
        log.info("🔑 OTP généré pour {} : {}", email, code);
        log.info("⏰ Valide pendant {} minutes", OTP_VALIDITY_MINUTES);
        log.info("==========================================");
        
        return code;
    }

    /**
     * Vérifier un OTP
     */
    public boolean verifyOtp(String email, String code) {
        Optional<OtpCode> otpOpt = otpRepository.findByEmailAndCodeAndUsedFalse(email, code);
        
        if (otpOpt.isEmpty()) {
            log.warn("OTP invalide pour {}", email);
            return false;
        }
        
        OtpCode otp = otpOpt.get();
        
        // Vérifier expiration
        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            log.warn("OTP expiré pour {}", email);
            return false;
        }
        
        // Marquer comme utilisé
        otp.setUsed(true);
        otpRepository.save(otp);
        
        log.info("✅ OTP vérifié avec succès pour {}", email);
        return true;
    }
    
    /**
     * Récupérer le userId associé à un OTP valide
     */
    public String getUserIdByEmail(String email) {
        return otpRepository.findTopByEmailAndUsedFalseOrderByCreatedAtDesc(email)
                .map(OtpCode::getUserId)
                .orElseThrow(() -> new RuntimeException("Aucun OTP en attente pour cet email"));
    }
}