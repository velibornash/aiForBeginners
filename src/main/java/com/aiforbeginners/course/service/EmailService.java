package com.aiforbeginners.course.service;

import com.aiforbeginners.course.model.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.course.name}")
    private String courseName;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Async
    public void sendCertificate(User user, byte[] pdfBytes, String certificateCode) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("onboarding@resend.dev", "AI for Beginners");
            helper.setTo(user.getEmail());
            helper.setSubject("Sertifikat - " + courseName);

            String html = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                    <div style="background: #1e3c72; color: white; padding: 20px; text-align: center;">
                        <h1 style="margin: 0;">AI for Beginners</h1>
                    </div>
                    <div style="padding: 30px; background: #f9f9f9;">
                        <h2 style="color: #1e3c72;">Cestitamo, %s!</h2>
                        <p>Uspesno ste polozili test iz kursa <strong>%s</strong>.</p>
                        <p>Vas rezultat je sacuvan i sertifikat je prilozen uz ovaj mejl.</p>
                        <div style="background: white; padding: 15px; border-radius: 8px; margin: 20px 0; border: 1px solid #ddd;">
                            <p style="margin: 5px 0;"><strong>Verifikacioni kod:</strong> %s</p>
                            <p style="margin: 5px 0;"><strong>Link za verifikaciju:</strong> 
                                <a href="%s/verify/%s">%s/verify/%s</a>
                            </p>
                        </div>
                        <p style="color: #666; font-size: 12px;">
                            Sertifikat je takodje dostupan za preuzimanje u vasem nalogu na kursu.
                        </p>
                    </div>
                    <div style="background: #1e3c72; color: white; padding: 10px; text-align: center; font-size: 12px;">
                        Kurs AI for Beginners
                    </div>
                </div>
                """.formatted(user.getFullName(), courseName, certificateCode, baseUrl, certificateCode, baseUrl, certificateCode);

            helper.setText(html, true);
            helper.addAttachment("sertifikat-ai-for-beginners.pdf", new ByteArrayResource(pdfBytes));

            mailSender.send(message);
            log.info("Certificate email sent to {}", user.getEmail());
        } catch (MessagingException e) {
            log.error("Failed to send certificate email to {}: {}", user.getEmail(), e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error sending email to {}: {}", user.getEmail(), e.getMessage());
        }
    }

    public void sendCredentials(User user, String rawPassword) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("onboarding@resend.dev", "AI for Beginners");
            helper.setTo(user.getEmail());
            helper.setSubject("Pristupni podaci - " + courseName);

            String html = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                    <div style="background: #1e3c72; color: white; padding: 20px; text-align: center;">
                        <h1 style="margin: 0;">AI for Beginners</h1>
                    </div>
                    <div style="padding: 30px; background: #f9f9f9;">
                        <h2 style="color: #1e3c72;">Pozdrav, %s!</h2>
                        <p>Kreiran vam je nalog za kurs <strong>%s</strong>.</p>
                        <div style="background: white; padding: 15px; border-radius: 8px; margin: 20px 0; border: 1px solid #ddd;">
                            <p style="margin: 5px 0;"><strong>Korisničko ime (email):</strong> %s</p>
                            <p style="margin: 5px 0;"><strong>Lozinka:</strong> %s</p>
                            <p style="margin: 5px 0;"><strong>Link za prijavu:</strong> <a href="%s/login">%s/login</a></p>
                        </div>
                    </div>
                    <div style="background: #1e3c72; color: white; padding: 10px; text-align: center; font-size: 12px;">
                        Kurs AI for Beginners
                    </div>
                </div>
                """.formatted(user.getFullName(), courseName, user.getEmail(), rawPassword, baseUrl, baseUrl);

            helper.setText(html, true);
            mailSender.send(message);
            log.info("Credentials email sent to {}", user.getEmail());
        } catch (MessagingException e) {
            log.error("Failed to send credentials email to {}: {}", user.getEmail(), e.getMessage());
            throw new RuntimeException("Greška pri slanju mejla: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error sending credentials email to {}: {}", user.getEmail(), e.getMessage());
            throw new RuntimeException("Greška pri slanju mejla: " + e.getMessage());
        }
    }
}
