package com.bookclub.graphql;

import com.bookclub.model.BookLoan;
import com.bookclub.service.BookLoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

// LoanQuery.java
@Controller
@RequiredArgsConstructor
public class LoanQuery {
    private final BookLoanService service;

    @QueryMapping
    public BookLoan bookActiveLoan(@Argument String bookId) {
        return service.findActiveForBook(bookId).orElse(null);
    }
}

