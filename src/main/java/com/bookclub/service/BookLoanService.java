package com.bookclub.service;

import com.bookclub.model.BookLoan;
import com.bookclub.repository.BookLoanRepository;
import com.bookclub.utils.LoanStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

// LoanService.java
@Service
@Transactional(readOnly = true)
public class BookLoanService {

    private final BookLoanRepository repo;

    public BookLoanService(BookLoanRepository repo) { this.repo = repo; }

    public Optional<BookLoan> findActiveForBook(String bookId) {
        return repo.findActiveByBookId(bookId, LoanStatus.ACTIVE);
    }

//    public Map<String, BookLoan> findActiveForBooks(Collection<String> bookIds) {
//        return repo.findActiveByBookIds(bookIds, LoanStatus.ACTIVE)
//                .stream().collect(Collectors.toMap(l -> l.getBook().getBookId(), Function.identity(),
//                        (a,b) -> a));
//    }
    public Map<String, BookLoan> findActiveForBooks(Collection<String> bookIds) {
        return repo.findActiveByBookIdsFetchMembers(bookIds, LoanStatus.ACTIVE).stream()
                .collect(Collectors.toMap(l -> l.getBook().getBookId(), Function.identity(), (a,b)->a));
    }

}

