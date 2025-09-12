package com.bookclub.service;



import com.bookclub.model.Book;
import com.bookclub.model.BookLoan;
import com.bookclub.utils.LoanStatus;
import com.bookclub.model.Member;
import com.bookclub.repository.BookLoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class LoanReadService {

    private final BookLoanRepository loanRepo;

    public LoanReadService(BookLoanRepository loanRepo) {
        this.loanRepo = loanRepo;
    }

    /**
     * Batch-loads the single ACTIVE loan (REQUESTED / HANDED_OVER / RETURN_REQUESTED)
     * for each bookId. Returns a map bookId -> active Loan.
     */
    public Map<String, BookLoan> findActiveByBookIds(Collection<String> bookIds) {
        if (bookIds == null || bookIds.isEmpty()) return Map.of();
        List<BookLoan> rows = loanRepo.findActiveByBookIdsFetchMembers(bookIds, LoanStatus.ACTIVE);
        Map<String, BookLoan> out = new LinkedHashMap<>();
        for (BookLoan l : rows) {
            String id = l.getBook().getBookId();
            // There should be at most one active loan per book (DB partial unique index),
            // but keep first just in case.
            out.putIfAbsent(id, l);
        }
        return out;
    }

    /** Convenience: active loan for a single book. */
    public Optional<BookLoan> findActiveForBook(String bookId) {
        if (bookId == null || bookId.isBlank()) return Optional.empty();
        return Optional.ofNullable(findActiveByBookIds(List.of(bookId)).get(bookId));
    }

    /**
     * Batch-loads the most recent RECEIVED loan for each bookId (used to derive
     * the current holder when there is no active loan). Returns a map bookId -> last RECEIVED Loan.
     */
    public Map<String, BookLoan> findMostRecentReceivedByBookIds(Collection<String> bookIds) {
        if (bookIds == null || bookIds.isEmpty()) return Map.of();
        List<BookLoan> rows = loanRepo.findReceivedByBookIdsOrderByMostRecent(bookIds, LoanStatus.RECEIVED);
        Map<String, BookLoan> out = new LinkedHashMap<>();
        for (BookLoan l : rows) {
            String id = l.getBook().getBookId();
            // Query is ordered by returnedAt DESC; keep first per book.
            out.putIfAbsent(id, l);
        }
        return out;
    }

    /** Convenience: last RECEIVED loan for a single book. */
    public Optional<BookLoan> findMostRecentReceivedForBook(String bookId) {
        if (bookId == null || bookId.isBlank()) return Optional.empty();
        return Optional.ofNullable(findMostRecentReceivedByBookIds(List.of(bookId)).get(bookId));
    }

    /**
     * Resolve "who currently holds the book" using loans:
     *   - Active loan → holder
     *   - Else most recent RECEIVED → receiver
     *   - Else → ownerFallback
     */
    public Member currentHolderFor(String bookId, Member ownerFallback) {
        return findActiveForBook(bookId).map(BookLoan::getHolder)
                .or(() -> findMostRecentReceivedForBook(bookId).map(BookLoan::getReceiver))
                .orElse(ownerFallback);
    }
}

