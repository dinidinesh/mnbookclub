package com.bookclub.controller;



import com.bookclub.model.*;
import com.bookclub.repository.*;
import com.bookclub.service.LoanReadService;
import com.bookclub.utils.LoanStatus;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Controller
public class ReturnMutationController {

    private final MemberRepository memberRepo;
    private final BookRepository bookRepo;
    private final BookLoanRepository loanRepo;
    private final LoanReadService loanRead;

    public ReturnMutationController(MemberRepository memberRepo, BookRepository bookRepo,
                                    BookLoanRepository loanRepo, LoanReadService loanRead) {
        this.memberRepo = memberRepo;
        this.bookRepo = bookRepo;
        this.loanRepo = loanRepo;
        this.loanRead = loanRead;
    }

    /* For the dropdown */
    @QueryMapping
    public List<Member> admins() {
        return memberRepo.findAdmins();
    }

    /* Close active loan and create a new RECEIVED row for the admin */
    @MutationMapping
    @Transactional
    public BookLoan returnBook(@Argument String bookId, @Argument String receiverId) {
        Book book = bookRepo.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));
        Member admin = memberRepo.findById(Long.valueOf(receiverId))
                .orElseThrow(() -> new IllegalArgumentException("Admin not found: " + receiverId));

        // find active loan for this book
        BookLoan active = loanRead.findActiveForBook(bookId)
                .orElseThrow(() -> new IllegalStateException("No active loan for this book"));

        // expire the active loan
        active.setStatus(LoanStatus.RECEIVED);
        active.setHolder(admin);  // now held by admin
        active.setReceiver(null);
        active.setReturnedAt(OffsetDateTime.now());
        loanRepo.save(active);

        // insert a synthetic RECEIVED row showing admin as current holder
        BookLoan snapshot = new BookLoan();
        snapshot.setBook(book);
        snapshot.setRequester(admin);              // safe placeholder
        snapshot.setHolder(admin);
        //snapshot.setReceiver(admin);
        snapshot.setStatus(LoanStatus.RECEIVED);
        snapshot.setRequestedAt(OffsetDateTime.now());
        snapshot.setReturnedAt(OffsetDateTime.now());
        loanRepo.save(snapshot);

        return active; // or snapshot; either is fine for the UI
    }
}
