package com.bookclub.repository;


import com.bookclub.dto.AppLoansProps;
import com.bookclub.model.Book;
import com.bookclub.model.BookLoan;
import com.bookclub.model.Member;
import com.bookclub.service.BookLoanService;
import com.bookclub.utils.LoanStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// imports
import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@Transactional(readOnly = true)
public class BookBatchMappings {

    private final BookLoanService loanService;
    private final AppLoansProps props;

    public BookBatchMappings(BookLoanService loanService, AppLoansProps props) {
        this.loanService = loanService;
        this.props = props;
    }

    // BookBatchMappings.java
    @BatchMapping(typeName = "Book", field = "activeLoan")
    public Map<Book, BookLoan> activeLoan(List<Book> books) {
        Map<String, BookLoan> activeLoans = loanService.findActiveForBooks(
                books.stream().map(Book::getBookId).toList()
        );
        Map<Book, BookLoan> result = new LinkedHashMap<>();
        for (Book book : books) {
            result.put(book, activeLoans.get(book.getBookId()));
        }
        return result;
    }

//    @BatchMapping(typeName = "Book", field = "borrower")
//    public Map<Book, Member> borrower(List<Book> books) {
//        // Legacy path: just echo legacy field (nulls allowed)
//        if (!props.enabled()) {
//            Map<Book, Member> m = new LinkedHashMap<>();
//            for (Book b : books) {
//                m.put(b, b.getBorrower()); // may be null, that's fine
//            }
//            return m;
//        }
//
//        Map<String, BookLoan> active = loanService.findActiveForBooks(
//                books.stream().map(Book::getBookId).toList());
//
//        Map<Book, Member> result = new LinkedHashMap<>();
//        for (Book b : books) {
//            BookLoan l = active.get(b.getBookId());
//            Member value = null;
//            if (l != null && (l.getStatus() == LoanStatus.HANDED_OVER || l.getStatus() == LoanStatus.RETURN_REQUESTED)) {
//                value = l.getRequester(); // may still be null if data incomplete
//            }
//            result.put(b, value); // allow null
//        }
//        return result;
//    }

//    @BatchMapping(typeName = "Book", field = "holdingMember")
//    public Map<Book, Member> holdingMember(List<Book> books) {
//        if (!props.enabled()) {
//            Map<Book, Member> m = new LinkedHashMap<>();
//            for (Book b : books) {
//                m.put(b, b.getHoldingMember());
//            }
//            return m;
//        }
//
//        Map<String, BookLoan> active = loanService.findActiveForBooks(
//                books.stream().map(Book::getBookId).toList());
//
//        Map<Book, Member> result = new LinkedHashMap<>();
//        for (Book b : books) {
//            BookLoan l = active.get(b.getBookId());
//            Member value = (l != null) ? l.getHolder() : b.getHoldingMember();
//            result.put(b, value); // may be null; allowed
//        }
//        return result;
//    }
}


