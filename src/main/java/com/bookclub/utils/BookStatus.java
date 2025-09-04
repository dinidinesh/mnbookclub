package com.bookclub.utils;

import com.bookclub.model.BookLoan;

import java.util.Optional;

/**
 * High-level status for a Book, derived from the active Loan (if any).
 * AVAILABLE  -> no active loan
 * REQUESTED  -> loan exists and is awaiting handover
 * BORROWED   -> loan handed over (or a return is in progress)
 */
public enum BookStatus {
    AVAILABLE,
    REQUESTED,
    BORROWED;

    /** Map a LoanStatus to BookStatus (no loan -> AVAILABLE). */
    public static BookStatus fromLoanStatus(LoanStatus loanStatus) {
        if (loanStatus == null) return AVAILABLE;
        return switch (loanStatus) {
            case REQUESTED -> REQUESTED;
            case HANDED_OVER, RETURN_REQUESTED -> BORROWED;
            case RECEIVED, CANCELLED, DECLINED, EXPIRED -> AVAILABLE;
        };
    }

    /** Convenience: derive from Optional<Loan>. */
    public static BookStatus derive(Optional<BookLoan> maybeLoan) {
        return maybeLoan
                .map(BookLoan::getStatus)
                .map(BookStatus::fromLoanStatus)
                .orElse(AVAILABLE);
    }
}

