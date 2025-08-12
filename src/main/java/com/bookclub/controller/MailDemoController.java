package com.bookclub.controller;

// DemoController.java
import com.bookclub.service.EmailsService;
import com.bookclub.service.TemplatedEmailService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ThreadLocalRandom;

import java.util.Map;

@RestController
@RequestMapping("/demo-mail")
@Validated
public class MailDemoController {
    //private final EmailService emailService;
    private final TemplatedEmailService templatedEmailService;

    //public MailDemoController(EmailService emailService) { this.emailService = emailService; }

    public MailDemoController(TemplatedEmailService templatedEmailService) {
        this.templatedEmailService = templatedEmailService;
    }



//    @GetMapping("/test-mail")
//    public String testMail() {
//        emailService.sendText("your-inbox@inbox.mailtrap.io", "Hello from local", "This is a test.");
//        emailService.sendHtml("your-inbox@inbox.mailtrap.io", "HTML test",
//                "<strong>Hi!</strong> This is an <em>HTML</em> test.");
//        return "Sent";
//    }

    // Quick GET for manual testing in a browser
    // http://localhost:8080/demo-mail/otp?to=your@inbox.mailtrap.io&name=Dinesh
    @GetMapping("/otp")
    public ResponseEntity<Map<String, String>> sendOtpGet(
            @RequestParam String to,
            @RequestParam String name) {

        String otp = genOtp();
        templatedEmailService.sendOtp(to, name, otp);
        return ResponseEntity.ok(Map.of("status", "sent", "to", to, "name", name, "otp", otp));
    }

    // POST version for frontend calls
    @PostMapping("/otp")
    public ResponseEntity<Map<String, String>> sendOtpPost(
            @Valid @RequestBody OtpRequest req) {

        String otp = (req.otp == null || req.otp.isBlank()) ? genOtp() : req.otp;
        templatedEmailService.sendOtp(req.to, req.name, otp);
        // If @Async is enabled in your service, return 202 to indicate "queued"
        return ResponseEntity.accepted().body(Map.of("message", "queued", "otp", otp));
    }

    private static String genOtp() {
        return String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1_000_000));
    }

    public static class OtpRequest {
        @NotBlank
        public String to;
        @NotBlank public String name;
        public String otp; // optional (if omitted, server generates one)
    }
}

