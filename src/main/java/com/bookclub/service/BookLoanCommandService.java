package com.bookclub.service;

import com.bookclub.model.Book;
import com.bookclub.model.BookLoan;
import com.bookclub.model.Member;
import com.bookclub.repository.BookLoanRepository;
import com.bookclub.repository.BookRepository;
import com.bookclub.repository.MemberRepository;
import com.bookclub.utils.LoanStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.OffsetDateTime;
import java.util.UUID;

// LoanCommandService.java
@Service
@Transactional
public class BookLoanCommandService {

    private final BookLoanRepository repo;
    private final BookRepository bookRepo;
    private final MemberRepository memberRepo;

    public BookLoanCommandService(BookLoanRepository r, BookRepository br, MemberRepository mr) {
        this.repo = r; this.bookRepo = br; this.memberRepo = mr;
    }

    public BookLoan requestBorrow(String bookId, long requesterId) {
        ensureNoActiveLoan(bookId);
        Book book = bookRepo.findById(bookId).orElseThrow();
        Member requester = memberRepo.findById(requesterId).orElseThrow();

        BookLoan loan = new BookLoan();
        loan.setBook(book);
        loan.setRequester(requester);
        //loan.setHolder(book.getHoldingMember()); // current holder must approve
        loan.setStatus(LoanStatus.REQUESTED);
        loan.setRequestedAt(OffsetDateTime.now());
        return repo.save(loan);
    }

    public BookLoan approveBorrow(UUID loanId, long actorId) {
        BookLoan l = repo.findById(loanId).orElseThrow();
        if (l.getStatus() != LoanStatus.REQUESTED) throw new IllegalStateException("Not REQUESTED");
        if (l.getHolder().getId() != actorId && !isAdmin(actorId)) throw new AccessDeniedException("Only holder/admin");

        l.setStatus(LoanStatus.HANDED_OVER);
        l.setHandedOverAt(OffsetDateTime.now());
        l.setHolder(l.getRequester());                  // borrower now holds it
        // Keep legacy column in sync during transition:
        //Book b = l.getBook();
        //b.setHoldingMember(l.getHolder());
        //bookRepo.save(b);

        return l;
    }

    public BookLoan requestReturn(UUID loanId, long borrowerId, long receiverId) {
        BookLoan l = repo.findById(loanId).orElseThrow();
        if (l.getStatus() != LoanStatus.HANDED_OVER) throw new IllegalStateException("Not HANDED_OVER");
        if (l.getRequester().getId() != borrowerId) throw new AccessDeniedException("Only borrower");

        l.setStatus(LoanStatus.RETURN_REQUESTED);
        l.setReceiver(memberRepo.findById(receiverId).orElseThrow());
        return l;
    }

    public BookLoan confirmReturn(UUID loanId, long actorId) {
        BookLoan l = repo.findById(loanId).orElseThrow();
        if (l.getStatus() != LoanStatus.RETURN_REQUESTED) throw new IllegalStateException("Not RETURN_REQUESTED");
        if (l.getReceiver() == null) throw new IllegalStateException("Receiver missing");
        if (l.getReceiver().getId() != actorId && !isAdmin(actorId)) throw new AccessDeniedException("Only receiver/admin");

        l.setStatus(LoanStatus.RECEIVED);
        l.setReturnedAt(OffsetDateTime.now());

        // Update legacy holder for UI consistency:
        //Book b = l.getBook();
        //b.setHoldingMember(l.getReceiver());
        //bookRepo.save(b);

        return l;
    }

    private void ensureNoActiveLoan(String bookId) {
        if (repo.findActiveByBookId(bookId, LoanStatus.ACTIVE).isPresent())
            throw new IllegalStateException("Active loan exists");
    }

    private boolean isAdmin(long memberId) { /* your check here */ return false; }
}

