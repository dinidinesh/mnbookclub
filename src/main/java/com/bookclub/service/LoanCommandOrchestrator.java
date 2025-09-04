// src/main/java/com/bookclub/service/LoanCommandOrchestrator.java
package com.bookclub.service;

import com.bookclub.model.Book;
import com.bookclub.model.Member;
import com.bookclub.model.BookLoan;
import com.bookclub.utils.LoanStatus;
import com.bookclub.repository.BookRepository;
import com.bookclub.repository.BookLoanRepository;
import com.bookclub.repository.MemberRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class LoanCommandOrchestrator {

    private final BookLoanRepository loanRepo;
    private final MemberRepository memberRepo;
    private final BookRepository bookRepo;
    private final BookLoanRepository loanRead;

    public LoanCommandOrchestrator(BookLoanRepository loanRepo, MemberRepository memberRepo,
                                   BookRepository bookRepo, BookLoanRepository loanRead) {
        this.loanRepo = loanRepo;
        this.memberRepo = memberRepo;
        this.bookRepo = bookRepo;
        this.loanRead = loanRead;
    }

    @Transactional
    public void seedLoansForNewBook(Book book, String holdingMemberId, String borrowerId) {
        if (borrowerId != null && !borrowerId.isBlank()) {
            Member borrower = mustMember(borrowerId);
            createHandedOverLoan(book, borrower);
            return;
        }
        if (holdingMemberId != null && !holdingMemberId.isBlank()) {
            Member holder = mustMember(holdingMemberId);
            if (book.getOwner() != null && !book.getOwner().getId().equals(holder.getId())) {
                createSyntheticReceivedLoan(book, holder);
            }
        }
    }

    @Transactional
    public void reconcileOnUpdate(Book book, String newHoldingMemberId, String newBorrowerId) {
        String bookId = book.getBookId();
        Map<String, BookLoan> activeMap = loanRead.findActiveByBookIds(List.of(bookId));
        Optional<BookLoan> activeOpt = Optional.ofNullable(activeMap.get(bookId));

        Member newHolder = (newHoldingMemberId != null && !newHoldingMemberId.isBlank())
                ? mustMember(newHoldingMemberId) : null;
        Member newBorrower = (newBorrowerId != null && !newBorrowerId.isBlank())
                ? mustMember(newBorrowerId) : null;

        if (newBorrower != null) {
            if (activeOpt.isPresent()) {
                BookLoan active = activeOpt.get();
                if (isBorrowed(active) && active.getRequester().getId().equals(newBorrower.getId())) return;
                Member receiver = firstNonNull(newHolder, book.getOwner());
                closeActiveAsReceived(active, receiver);
            }
            createHandedOverLoan(book, newBorrower);
            return;
        }

        if (newBorrowerId != null && newBorrower == null && activeOpt.isPresent()) {
            Member receiver = firstNonNull(newHolder, book.getOwner());
            closeActiveAsReceived(activeOpt.get(), receiver);
        }

        if (newHolder != null && activeOpt.isEmpty()) {
            Member current = resolveCurrentHolder(book);
            if (current == null || !current.getId().equals(newHolder.getId())) {
                createSyntheticReceivedLoan(book, newHolder);
            }
        }
    }

    private Member resolveCurrentHolder(Book book) {
        String id = book.getBookId();
        Member fromActive = Optional.ofNullable(loanRead.findActiveByBookIds(List.of(id)).get(id))
                .map(BookLoan::getHolder).orElse(null);
        if (fromActive != null) return fromActive;

        Member fromReceived = Optional.ofNullable(loanRead.findMostRecentReceivedByBookIds(List.of(id)).get(id))
                .map(BookLoan::getReceiver).orElse(null);
        return (fromReceived != null) ? fromReceived : book.getOwner();
    }

    private Member mustMember(String id) {
        return memberRepo.findById(Long.valueOf(id))
                .orElseThrow(() -> new IllegalArgumentException("Invalid memberId: " + id));
    }

    private static boolean isBorrowed(BookLoan l) {
        return l.getStatus() == LoanStatus.HANDED_OVER || l.getStatus() == LoanStatus.RETURN_REQUESTED;
    }

    private void createHandedOverLoan(Book book, Member borrower) {
        BookLoan l = new BookLoan();
        l.setBook(book);
        l.setRequester(borrower);
        l.setHolder(borrower);
        l.setStatus(LoanStatus.HANDED_OVER);
        l.setRequestedAt(OffsetDateTime.now());
        l.setHandedOverAt(OffsetDateTime.now());
        loanRepo.save(l);
    }

    private void createSyntheticReceivedLoan(Book book, Member receiver) {
        BookLoan l = new BookLoan();
        l.setBook(book);
        l.setRequester(receiver);
        l.setHolder(receiver);
        l.setReceiver(receiver);
        l.setStatus(LoanStatus.RECEIVED);
        l.setRequestedAt(OffsetDateTime.now());
        l.setReturnedAt(OffsetDateTime.now());
        loanRepo.save(l);
    }

    private void closeActiveAsReceived(BookLoan active, Member receiver) {
        if (receiver == null) throw new IllegalArgumentException("Receiver required to close active loan");
        active.setStatus(LoanStatus.RECEIVED);
        active.setReceiver(receiver);
        active.setReturnedAt(OffsetDateTime.now());
        loanRepo.save(active);
    }

    private static <T> T firstNonNull(T a, T b) { return (a != null) ? a : b; }
}