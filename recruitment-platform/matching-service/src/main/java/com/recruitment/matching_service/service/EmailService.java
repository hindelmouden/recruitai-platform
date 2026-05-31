package com.recruitment.matching_service.service;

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
     * Email d'acceptation de candidature
     */
    public void sendAcceptanceEmail(String toEmail, String firstName, String jobTitle, double score) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, "RecruitAI");
            helper.setTo(toEmail);
            helper.setSubject("🎉 Votre candidature a été acceptée !");
            
            String html = buildAcceptanceTemplate(firstName, jobTitle, score);
            helper.setText(html, true);
            
            mailSender.send(message);
            log.info("✅ Email d'acceptation envoyé à : {}", toEmail);
            
        } catch (Exception e) {
            log.error("❌ Erreur envoi email acceptation : {}", e.getMessage());
        }
    }

    /**
     * Email de refus de candidature
     */
    public void sendRejectionEmail(String toEmail, String firstName, String jobTitle) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, "RecruitAI");
            helper.setTo(toEmail);
            helper.setSubject("📋 Mise à jour de votre candidature");
            
            String html = buildRejectionTemplate(firstName, jobTitle);
            helper.setText(html, true);
            
            mailSender.send(message);
            log.info("✅ Email de refus envoyé à : {}", toEmail);
            
        } catch (Exception e) {
            log.error("❌ Erreur envoi email refus : {}", e.getMessage());
        }
    }

    /**
     * Template HTML - ACCEPTATION
     */
    private String buildAcceptanceTemplate(String firstName, String jobTitle, double score) {
        return """
            <!DOCTYPE html>
            <html>
            <head><meta charset="UTF-8"></head>
            <body style="font-family: Arial, sans-serif; background: #f5f5f5; padding: 20px; margin: 0;">
                <div style="max-width: 600px; margin: 0 auto; background: white; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 20px rgba(0,0,0,0.1);">
                    
                    <!-- Header avec animation de fête -->
                    <div style="background: linear-gradient(135deg, #00c853, #00e676); padding: 40px; text-align: center;">
                        <div style="font-size: 64px; margin-bottom: 10px;">🎉</div>
                        <h1 style="color: white; margin: 0; font-size: 26px;">Félicitations %s !</h1>
                        <p style="color: white; opacity: 0.95; margin: 8px 0 0 0; font-size: 15px;">
                            Votre candidature a été acceptée
                        </p>
                    </div>
                    
                    <!-- Body -->
                    <div style="padding: 32px;">
                        <h2 style="color: #1a1a1a; margin-top: 0; font-size: 20px;">
                             Excellente nouvelle !
                        </h2>
                        
                        <p style="color: #555; font-size: 15px; line-height: 1.6;">
                            Nous avons le plaisir de vous informer que votre candidature pour le poste de :
                        </p>
                        
                        <!-- Job Title Box -->
                        <div style="background: linear-gradient(135deg, #f0fff4, #c8e6c9); padding: 20px; border-radius: 10px; text-align: center; margin: 20px 0; border-left: 4px solid #00c853;">
                            <p style="margin: 0; color: #666; font-size: 12px; text-transform: uppercase; letter-spacing: 1px;">Poste</p>
                            <h3 style="margin: 8px 0 0 0; color: #1a1a1a; font-size: 20px;">%s</h3>
                        </div>
                        
                        <p style="color: #555; font-size: 15px; line-height: 1.6;">
                            <strong style="color: #00c853;">✅ A été ACCEPTÉE</strong> par le recruteur !
                        </p>
                        
                        <!-- Score badge -->
                        <div style="background: #f8f9ff; padding: 16px; border-radius: 10px; text-align: center; margin: 20px 0;">
                            <p style="margin: 0 0 8px 0; color: #666; font-size: 13px;">Votre score de matching IA :</p>
                            <div style="font-size: 36px; font-weight: 700; color: #5b6ee8;">%.0f%%</div>
                        </div>
                        
                        <h3 style="color: #1a1a1a; font-size: 16px; margin-top: 24px;"> 📞 Prochaines étapes</h3>
                        <p style="color: #555; font-size: 14px; line-height: 1.6;">
                            Le recruteur va vous contacter prochainement pour discuter des détails et organiser un entretien.
                            <br><br>
                            Préparez-vous bien et restez disponible !
                        </p>
                        
                        <!-- CTA Button -->
                        <div style="text-align: center; margin: 32px 0;">
                            <a href="http://localhost:4200/candidate/my-applications" 
                               style="background: linear-gradient(135deg, #00c853, #00e676); color: white; padding: 14px 32px; border-radius: 8px; text-decoration: none; font-weight: 600; display: inline-block;">
                                📋 Voir mes candidatures
                            </a>
                        </div>
                        
                        <p style="color: #999; font-size: 13px; text-align: center; margin-top: 24px;">
                            Nous vous souhaitons bonne chance pour la suite ! 
                        </p>
                    </div>
                    
                    <!-- Footer -->
                    <div style="background: #fafafa; padding: 20px; text-align: center; border-top: 1px solid #eee;">
                        <p style="color: #999; font-size: 12px; margin: 0;">
                            © 2026 RecruitAI - Plateforme de Recrutement Intelligente
                        </p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(firstName, jobTitle, score);
    }

    /**
     * Template HTML - REFUS
     */
    private String buildRejectionTemplate(String firstName, String jobTitle) {
        return """
            <!DOCTYPE html>
            <html>
            <head><meta charset="UTF-8"></head>
            <body style="font-family: Arial, sans-serif; background: #f5f5f5; padding: 20px; margin: 0;">
                <div style="max-width: 600px; margin: 0 auto; background: white; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 20px rgba(0,0,0,0.1);">
                    
                    <!-- Header -->
                    <div style="background: linear-gradient(135deg, #5b6ee8, #764ba2); padding: 40px; text-align: center;">
                        <div style="font-size: 56px; margin-bottom: 10px;">📋</div>
                        <h1 style="color: white; margin: 0; font-size: 24px;">Bonjour %s</h1>
                        <p style="color: white; opacity: 0.9; margin: 8px 0 0 0; font-size: 14px;">
                            Mise à jour de votre candidature
                        </p>
                    </div>
                    
                    <!-- Body -->
                    <div style="padding: 32px;">
                        <p style="color: #555; font-size: 15px; line-height: 1.7;">
                            Nous vous remercions sincèrement de votre candidature pour le poste de :
                        </p>
                        
                        <!-- Job Title Box -->
                        <div style="background: #fafbfd; padding: 20px; border-radius: 10px; text-align: center; margin: 20px 0; border-left: 4px solid #5b6ee8;">
                            <h3 style="margin: 0; color: #1a1a1a; font-size: 18px;">%s</h3>
                        </div>
                        
                        <p style="color: #555; font-size: 15px; line-height: 1.7;">
                            Après un examen attentif de votre profil, nous regrettons de vous informer que <strong>nous ne pourrons pas donner suite</strong> à votre candidature pour cette offre.
                        </p>
                        
                        <p style="color: #555; font-size: 15px; line-height: 1.7;">
                            Cette décision ne remet absolument pas en cause vos compétences. De nombreux candidats qualifiés se sont positionnés sur ce poste et le choix a été particulièrement difficile.
                        </p>
                        
                        <!-- Encouragement -->
                        <div style="background: linear-gradient(135deg, #f8f9ff, #f0f2ff); padding: 20px; border-radius: 10px; margin: 24px 0; text-align: center;">
                            <h3 style="color: #5b6ee8; margin-top: 0; font-size: 16px;">💪 Ne baissez pas les bras !</h3>
                            <p style="color: #555; font-size: 14px; margin: 8px 0 0 0; line-height: 1.6;">
                                D'autres opportunités vous attendent sur RecruitAI.<br>
                                Notre IA vous proposera de nouvelles offres adaptées à votre profil.
                            </p>
                        </div>
                        
                        <h3 style="color: #1a1a1a; font-size: 16px;">💡 Nos conseils</h3>
                        <ul style="color: #555; font-size: 14px; line-height: 1.8;">
                            <li>Continuez à enrichir votre profil</li>
                            <li>Mettez à jour vos compétences</li>
                            <li>Postulez à d'autres offres adaptées</li>
                            <li>Utilisez notre assistant IA pour des conseils</li>
                        </ul>
                        
                        <!-- CTA Button -->
                        <div style="text-align: center; margin: 32px 0;">
                            <a href="http://localhost:4200/candidate/jobs" 
                               style="background: linear-gradient(135deg, #5b6ee8, #764ba2); color: white; padding: 14px 32px; border-radius: 8px; text-decoration: none; font-weight: 600; display: inline-block;">
                                🔍 Découvrir d'autres offres
                            </a>
                        </div>
                        
                        <p style="color: #999; font-size: 13px; text-align: center; margin-top: 24px; line-height: 1.6;">
                            Nous vous souhaitons beaucoup de succès dans votre recherche.<br>
                            L'équipe RecruitAI 🌟
                        </p>
                    </div>
                    
                    <!-- Footer -->
                    <div style="background: #fafafa; padding: 20px; text-align: center; border-top: 1px solid #eee;">
                        <p style="color: #999; font-size: 12px; margin: 0;">
                            © 2026 RecruitAI - Plateforme de Recrutement Intelligente
                        </p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(firstName, jobTitle);
    }
}