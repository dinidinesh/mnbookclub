package com.bookclub.controller;



import com.bookclub.dto.AppLoansProps;
import com.bookclub.service.LoanReadService;
import com.bookclub.model.*;
import com.bookclub.repository.BookRepository;
import com.bookclub.repository.BookLoanRepository;
import com.bookclub.repository.MemberRepository;
import com.bookclub.service.TemplatedEmailService;
import com.bookclub.utils.LoanStatus;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.OffsetDateTime;
import java.util.Map;

@Controller
public class BorrowMutationController {

    private final BookRepository bookRepo;
    private final MemberRepository memberRepo;
    private final BookLoanRepository loanRepo;
    private final LoanReadService loanRead;
    private final TemplatedEmailService emailSvc;
    private final AppLoansProps AppLoansProps;


    public BorrowMutationController(BookRepository bookRepo, MemberRepository memberRepo,
                                    BookLoanRepository loanRepo, LoanReadService loanRead,
                                    TemplatedEmailService emailSvc, com.bookclub.dto.AppLoansProps appLoansProps) {
        this.bookRepo = bookRepo;
        this.memberRepo = memberRepo;
        this.loanRepo = loanRepo;
        this.loanRead = loanRead;
        this.emailSvc = emailSvc;
        AppLoansProps = appLoansProps;
    }

    @MutationMapping
    @Transactional
    public BookLoan requestBorrow(@Argument String bookId, @Argument String requesterId) {
        Book book = bookRepo.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));
        Member requester = memberRepo.findById(Long.valueOf(requesterId))
                .orElseThrow(() -> new IllegalArgumentException("Requester not found: " + requesterId));

        // Prevent admins from requesting (also hide button in UI)
        if (requester.getRole() != null && requester.getRole().equalsIgnoreCase("ADMIN")) {
            throw new IllegalStateException("Admins cannot request to borrow.");
        }

        // Ensure no active loan already exists
//        if (loanRead.findActiveForBook(bookId).isPresent()) {
//            throw new IllegalStateException("Book currently not available.");`
//        }

        // Who currently holds it? (active.holder → last RECEIVED.receiver → owner → null)
        Member currentHolder = loanRead.currentHolderFor(bookId, book.getOwner());
        //First set the status expired
        BookLoan statusUpdate = new BookLoan();
        statusUpdate.setBook(book);
        statusUpdate.setStatus(LoanStatus.EXPIRED);
        loanRepo.save(statusUpdate);
        System.out.println("Status updated to expired");
        loanRepo.flush();
        System.out.println("Flushed");
        // Create REQUESTED loan (holder may be null if even owner is null)
        BookLoan l = new BookLoan();
        l.setBook(book);
        l.setRequester(requester);
        //l.setHolder(currentHolder != null ? currentHolder : requester); // satisfy NOT NULL if needed
        l.setStatus(LoanStatus.REQUESTED);
        l.setRequestedAt(OffsetDateTime.now());
        l = loanRepo.save(l);

        loanRepo.flush();

        //String baseUrl = buildLendUrl(AppLoansProps, l.getLoanId().toString());
        //String baseUrl = buildLendUrl(AppLoansProps.baseUrl(), AppLoansProps.lendPath(), l.getLoanId().toString());
        String lendUrl = UriComponentsBuilder.fromHttpUrl(AppLoansProps.baseUrl())
                .path(AppLoansProps.lendPath())
                .queryParam("b", l.getBook().getBookId())
                .buildAndExpand(l.getLoanId().toString())      // or saved.getLoanNo()
                .toUriString();

        // Email holder or fallback address
        emailSvc.sendBorrowRequested(l, requester, currentHolder, lendUrl);
        return l;
    }

    @MutationMapping
    @Transactional
    public BookLoan approveBorrow(@Argument String loanId) {

         BookLoan l = loanRepo.findById(java.util.UUID.fromString(loanId))
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));
        if (l.getStatus() != LoanStatus.REQUESTED) throw new IllegalStateException("Not REQUESTED");

        // TODO: get current user and ensure they're the holder or admin
        l.setStatus(LoanStatus.HANDED_OVER);
        l.setHandedOverAt(java.time.OffsetDateTime.now());
        l.setHolder(null);
        l.setReceiver(l.getRequester());// borrower now holds it
        return loanRepo.save(l);
    }

}

