package com.recruitment.user_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Envoyer le code OTP par email
     */
    public void sendOtpEmail(String toEmail, String firstName, String otpCode) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, "RecruitAI");
            helper.setTo(toEmail);
            helper.setSubject("🔐 Code de vérification RecruitAI");
            
            String htmlContent = buildOtpEmailTemplate(firstName, otpCode);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            
            log.info("✅ Email OTP envoyé à : {}", toEmail);
            
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            log.error("❌ Erreur envoi email : {}", e.getMessage());
            throw new RuntimeException("Erreur lors de l'envoi de l'email");
        }
    }

    /**
     * Email de bienvenue après activation
     */
    public void sendWelcomeEmail(String toEmail, String firstName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, "RecruitAI");
            helper.setTo(toEmail);
            helper.setSubject("🎉 Bienvenue sur RecruitAI !");
            
            String htmlContent = buildWelcomeEmailTemplate(firstName);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("✅ Email de bienvenue envoyé à : {}", toEmail);
            
        } catch (Exception e) {
            log.error("❌ Erreur envoi email : {}", e.getMessage());
        }
    }

    /**
     * Template HTML pour OTP
     */
    private String buildOtpEmailTemplate(String firstName, String otp) {
        return """
            <!DOCTYPE html>
            <html>
            <head><meta charset="UTF-8"></head>
            <body style="font-family: Arial, sans-serif; background: #f5f5f5; margin: 0; padding: 20px;">
                <div style="max-width: 600px; margin: 0 auto; background: white; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 20px rgba(0,0,0,0.1);">
                    
                    <!-- Header -->
                    <div style="background: linear-gradient(135deg, #5b6ee8, #764ba2); padding: 40px; text-align: center;">
                        <h1 style="color: white; margin: 0; font-size: 28px;">🚀 RecruitAI</h1>
                        <p style="color: white; opacity: 0.9; margin: 8px 0 0 0;">Plateforme de Recrutement Intelligente</p>
                    </div>
                    
                    <!-- Body -->
                    <div style="padding: 40px;">
                        <h2 style="color: #1a1a1a; margin-top: 0;">Bonjour %s ! 👋</h2>
                        
                        <p style="color: #555; font-size: 15px; line-height: 1.6;">
                            Merci de vous être inscrit(e) sur <strong>RecruitAI</strong> !
                        </p>
                        
                        <p style="color: #555; font-size: 15px; line-height: 1.6;">
                            Pour activer votre compte, veuillez utiliser le code de vérification ci-dessous :
                        </p>
                        
                        <!-- OTP Box -->
                        <div style="background: linear-gradient(135deg, #f8f9ff, #f0f2ff); padding: 30px; border-radius: 12px; text-align: center; margin: 30px 0; border: 2px dashed #5b6ee8;">
                            <p style="color: #666; margin: 0 0 10px 0; font-size: 12px; text-transform: uppercase; letter-spacing: 2px;">Votre code OTP</p>
                            <div style="font-size: 42px; font-weight: 700; color: #5b6ee8; letter-spacing: 8px; font-family: 'Courier New', monospace;">
                                %s
                            </div>
                            <p style="color: #999; margin: 15px 0 0 0; font-size: 13px;">
                                ⏰ Valide pendant <strong>10 minutes</strong>
                            </p>
                        </div>
                        
                        <p style="color: #555; font-size: 14px; line-height: 1.6;">
                            Si vous n'avez pas créé de compte sur RecruitAI, veuillez ignorer cet email.
                        </p>
                        
                        <div style="border-top: 1px solid #eee; padding-top: 20px; margin-top: 30px;">
                            <p style="color: #999; font-size: 12px; line-height: 1.6;">
                                🔒 Pour des raisons de sécurité, ne partagez jamais ce code avec qui que ce soit.<br>
                                Notre équipe ne vous demandera jamais votre code par téléphone ou email.
                            </p>
                        </div>
                    </div>
                    
                    <!-- Footer -->
                    <div style="background: #fafafa; padding: 20px; text-align: center; border-top: 1px solid #eee;">
                        <p style="color: #999; font-size: 12px; margin: 0;">
                            © 2026 RecruitAI - Tous droits réservés
                        </p>
                        <p style="color: #999; font-size: 11px; margin: 4px 0 0 0;">
                            Cet email a été envoyé automatiquement, merci de ne pas y répondre.
                        </p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(firstName, otp);
    }

    /**
     * Template HTML pour email de bienvenue
     */
    private String buildWelcomeEmailTemplate(String firstName) {
        return """
            <!DOCTYPE html>
            <html>
            <head><meta charset="UTF-8"></head>
            <body style="font-family: Arial, sans-serif; background: #f5f5f5; padding: 20px;">
                <div style="max-width: 600px; margin: 0 auto; background: white; border-radius: 12px; overflow: hidden;">
                    <div style="background: linear-gradient(135deg, #5b6ee8, #764ba2); padding: 40px; text-align: center;">
                        <h1 style="color: white; margin: 0;">🎉 Bienvenue %s !</h1>
                    </div>
                    <div style="padding: 40px;">
                        <p>Votre compte RecruitAI est maintenant <strong>activé</strong> ! 🚀</p>
                        <p>Vous pouvez dès à présent :</p>
                        <ul>
                            <li>📄 Uploader votre CV</li>
                            <li>🔍 Rechercher des offres d'emploi</li>
                            <li>🤖 Bénéficier du matching IA</li>
                            <li>💼 Postuler aux postes qui vous intéressent</li>
                        </ul>
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="http://localhost:4200" style="background: #5b6ee8; color: white; padding: 12px 30px; border-radius: 8px; text-decoration: none; font-weight: 600;">
                                Accéder à RecruitAI
                            </a>
                        </div>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(firstName);
    }
}