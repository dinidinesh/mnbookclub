package com.bookclub.service;

// TemplatedEmailService.java (only if you want templates)
import com.bookclub.model.BookLoan;
import com.bookclub.model.Member;
import org.springframework.util.StringUtils;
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


    public void sendBorrowRequested(BookLoan l, Member requester, Member currentHolder, String lendUrl) {
        System.out.println("Lend URL in service before sending email " + lendUrl);
        Context ctx = new Context();
        System.out.println("Sending borrow request email to " + (currentHolder != null ? currentHolder.getEmail() : "no one (null)"));
        System.out.println("Book title: " + l.getBook().getBookName());
        System.out.println("Book ID: " + l.getBook().getBookId());
        ctx.setVariable("requesterName", requester.getMemberName());
        ctx.setVariable("bookTitle", l.getBook().getBookName());
        ctx.setVariable("loanId", l.getLoanId());
        ctx.setVariable("bookId", l.getBook().getBookId());
        ctx.setVariable("requesterEmail", requester.getEmail());
        ctx.setVariable("currentHolderName", currentHolder != null ? currentHolder.getMemberName() : "nethrudinu@gmail.com");
        ctx.setVariable("lendUrl", lendUrl);
        String html = templateEngine.process("borrow-requested-email", ctx);
        String to = (currentHolder != null && StringUtils.hasText(currentHolder.getEmail()))
                ? currentHolder.getEmail()
                : "nethrudinu@gmail.com"; // e.g. "dini@yahoo.com" from config
        // borrow-requested-email.html
        emailService.sendHtml(to, "Book Borrow Request (Book Club)", html);
    }
}

