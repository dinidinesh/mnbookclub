package com.bookclub.repository;

import com.bookclub.model.BookLoan;
import com.bookclub.utils.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.*;
import java.util.stream.Collectors;

public interface BookLoanRepository extends JpaRepository<BookLoan, java.util.UUID> {

    /**
     * Single-book active loan (REQUESTED/HANDED_OVER/RETURN_REQUESTED).
     * Fetch-joins book and members. There should be at most one row due to your partial unique index.
     */
    @Query("""
      select l from BookLoan l
      join fetch l.book b
      left join fetch l.requester
      left join fetch l.holder
      left join fetch l.receiver
      where b.bookId = :bookId and l.status in :statuses
      """)
    Optional<BookLoan> findActiveByBookId(@Param("bookId") String bookId,
                                          @Param("statuses") Collection<LoanStatus> statuses);

    /**
     * Candidate active loans for many books. Kept for compatibility; prefer the *FetchMembers variant* below.
     */
    @Query("""
      select l from BookLoan l
      where l.book.bookId in :bookIds and l.status in :statuses
      """)
    List<BookLoan> findActiveByBookIds(@Param("bookIds") Collection<String> bookIds,
                                       @Param("statuses") Collection<LoanStatus> statuses);

    /**
     * Candidate active loans for many books, with members fetched and a deterministic order:
     * latest active first by COALESCE(handedOverAt, requestedAt) desc.
     */
    @Query("""
      select l from BookLoan l
      join fetch l.book b
      left join fetch l.requester r
      left join fetch l.holder h
      left join fetch l.receiver rc
      where b.bookId in :bookIds and l.status in :statuses
      order by coalesce(l.handedOverAt, l.requestedAt) desc
      """)
    List<BookLoan> findActiveByBookIdsFetchMembers(@Param("bookIds") Collection<String> bookIds,
                                                   @Param("statuses") Collection<LoanStatus> statuses);

    /**
     * Most recent RECEIVED rows for many books (used as fallback holder).
     * We fetch-join book + receiver (new holder) and order by returnedAt desc globally.
     */
    @Query("""
      select l from BookLoan l
      join fetch l.book b
      left join fetch l.receiver rc
      where b.bookId in :bookIds and l.status = :received
      order by l.returnedAt desc
      """)
    List<BookLoan> findReceivedByBookIdsOrderByMostRecent(@Param("bookIds") Collection<String> bookIds,
                                                          @Param("received") LoanStatus received);

    // --- Convenience defaults for resolvers/services -------------------------

    /**
     * Active = REQUESTED, HANDED_OVER, RETURN_REQUESTED.
     * Returns one entry per bookId; if multiples appear (shouldn’t), the first due to ordering is the latest.
     */
    default Map<String, BookLoan> findActiveByBookIds(List<String> bookIds) {
        if (bookIds == null || bookIds.isEmpty()) return Collections.emptyMap();
        List<BookLoan> loans = findActiveByBookIdsFetchMembers(
                bookIds,
                List.of(LoanStatus.REQUESTED, LoanStatus.HANDED_OVER, LoanStatus.RETURN_REQUESTED)
        );
        // Because the query orders latest-first, the first put wins = latest.
        Map<String, BookLoan> map = new LinkedHashMap<>();
        for (BookLoan l : loans) {
            String id = l.getBook().getBookId();
            map.putIfAbsent(id, l);
        }
        return map;
    }

    /**
     * Most recent RECEIVED per book.
     * We iterate once over a list ordered by returnedAt desc and keep the first for each bookId.
     */
    default Map<String, BookLoan> findMostRecentReceivedByBookIds(List<String> bookIds) {
        if (bookIds == null || bookIds.isEmpty()) return Collections.emptyMap();
        List<BookLoan> loans = findReceivedByBookIdsOrderByMostRecent(bookIds, LoanStatus.HANDED_OVER);
        Map<String, BookLoan> result = new LinkedHashMap<>();
        for (BookLoan loan : loans) {
            String id = loan.getBook().getBookId();
            result.putIfAbsent(id, loan);
        }
        return result;
    }
}