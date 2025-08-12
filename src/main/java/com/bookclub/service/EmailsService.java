package com.bookclub.service;
// EmailService.java
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamSource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailsService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from:no-reply@localhost}")
    private String defaultFrom;

    public EmailsService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /** Plain-text email */
    @Async // remove @Async if you don’t want async
    public void sendText(String to, String subject, String body) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(defaultFrom);
        msg.setTo(to);
        msg.setSubject(subject);
        msg.setText(body);
        mailSender.send(msg);
    }

    /** HTML email */
    @Async
    public void sendHtml(String to, String subject, String html) {
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, false, "UTF-8");
            helper.setFrom(defaultFrom);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true); // true = HTML
            mailSender.send(mime);
        } catch (MailException | jakarta.mail.MessagingException ex) {
            // log & rethrow or handle; for local dev logging is enough
            throw new RuntimeException("Failed to send HTML email", ex);
        }
    }

    /** HTML email with a small attachment (optional) */
    @Async
    public void sendHtmlWithAttachment(String to, String subject, String html,
                                       byte[] bytes, String filename, String contentType) {
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, true, "UTF-8"); // multipart = true
            helper.setFrom(defaultFrom);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);

            InputStreamSource src = new ByteArrayResource(bytes);
            helper.addAttachment(filename, src, contentType);

            mailSender.send(mime);
        } catch (MailException | jakarta.mail.MessagingException ex) {
            throw new RuntimeException("Failed to send HTML email with attachment", ex);
        }
    }

    /** Nice helper for your flow: registration OTP */
    @Async
    public void sendOtp(String to, String name, String otp) {
        String subject = "Verify your email (Book Club)";
        // Keep it simple or swap to a Thymeleaf template (below)
        String html = """
            <div style="font-family:Arial,sans-serif;line-height:1.6">
              <h2>Welcome, %s!</h2>
              <p>Use the one-time code below to verify your email:</p>
              <div style="font-size:24px;font-weight:700;letter-spacing:2px">%s</div>
              <p>This code expires in 10 minutes.</p>
              <hr>
              <p style="font-size:12px;color:#666">If you didn't request this, ignore this email.</p>
            </div>
        """.formatted(name, otp);
        sendHtml(to, subject, html);
    }
}

