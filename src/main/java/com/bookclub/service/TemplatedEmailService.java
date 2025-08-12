package com.bookclub.service;

// TemplatedEmailService.java (only if you want templates)
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.springframework.stereotype.Service;

@Service
public class TemplatedEmailService {
    private final EmailsService emailService;
    private final TemplateEngine templateEngine;

    public TemplatedEmailService(EmailsService emailService, TemplateEngine templateEngine) {
        this.emailService = emailService;
        this.templateEngine = templateEngine;
    }

    public void sendOtp(String to, String name, String otp) {
        Context ctx = new Context();
        ctx.setVariable("name", name);
        ctx.setVariable("otp", otp);
        String html = templateEngine.process("otp-email", ctx); // otp-email.html
        emailService.sendHtml(to, "Verify your email (Book Club)", html);
    }
}

