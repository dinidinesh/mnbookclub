// src/main/java/com/bookclub/repository/BookLoanRepository.java
package com.bookclub.repository;

import com.bookclub.model.BookLoan;
import com.bookclub.utils.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.*;
import java.util.stream.Collectors;

public interface BookLoanRepository extends JpaRepository<BookLoan, UUID> {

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

    @Query("""
      select l from BookLoan l
      where l.book.bookId in :bookIds and l.status in :statuses
      """)
    List<BookLoan> findActiveByBookIds(@Param("bookIds") Collection<String> bookIds,
                                       @Param("statuses") Collection<LoanStatus> statuses);

    @Query("""
    select l from BookLoan l
    join fetch l.book b
    left join fetch l.requester r
    left join fetch l.holder h
    where b.bookId in :bookIds and l.status in :statuses
    """)
    List<BookLoan> findActiveByBookIdsFetchMembers(@Param("bookIds") Collection<String> bookIds,
                                                   @Param("statuses") Collection<LoanStatus> statuses);

    @Query("SELECT bl FROM BookLoan bl WHERE bl.book.bookId IN :bookIds AND bl.status = 'RECEIVED' ORDER BY bl.returnedAt DESC")
    List<BookLoan> findReceivedByBookIdsOrderByMostRecent(@Param("bookIds") Collection<String> bookIds);

    // --- Added methods for orchestrator ---

    default Map<String, BookLoan> findActiveByBookIds(List<String> bookIds) {
        List<BookLoan> loans = findActiveByBookIdsFetchMembers(bookIds, List.of(LoanStatus.HANDED_OVER, LoanStatus.RETURN_REQUESTED));
        return loans.stream()
                .collect(Collectors.toMap(l -> l.getBook().getBookId(), l -> l, (a, b) -> a));
    }

    default Map<String, BookLoan> findMostRecentReceivedByBookIds(List<String> bookIds) {
        List<BookLoan> loans = findReceivedByBookIdsOrderByMostRecent(bookIds);
        Map<String, BookLoan> result = new HashMap<>();
        for (BookLoan loan : loans) {
            String bookId = loan.getBook().getBookId();
            if (!result.containsKey(bookId)) {
                result.put(bookId, loan);
            }
        }
        return result;
    }
}