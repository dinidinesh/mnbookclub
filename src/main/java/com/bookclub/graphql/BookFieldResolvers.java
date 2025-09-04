package com.bookclub.graphql;

import com.bookclub.dto.AppLoansProps;

import com.bookclub.model.Book;
import com.bookclub.model.BookLoan;
import com.bookclub.model.Member;
import com.bookclub.service.BookLoanService;
import com.bookclub.utils.BookStatus;
import com.bookclub.utils.LoanStatus;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
//import org.springframework.graphql.data.method.annotation.GraphQlController;
import org.springframework.stereotype.Controller;


// BookFieldResolvers.java
@Controller
public class BookFieldResolvers {

    private final BookLoanService loanService;
    private final AppLoansProps props;

    public BookFieldResolvers(BookLoanService loanService, AppLoansProps props) {
        this.loanService = loanService; this.props = props;
    }

//    @SchemaMapping(typeName = "Book", field = "borrower")
//    public Member borrower(Book book) {
//        if (!props.enabled()) return book.getBorrower(); // legacy column for safety
//        return loanService.findActiveForBook(book.getBookId())
//                .filter(l -> l.getStatus() == LoanStatus.HANDED_OVER
//                        || l.getStatus() == LoanStatus.RETURN_REQUESTED)
//                .map(BookLoan::getRequester)
//                .orElse(null);
//    }
//
//    @SchemaMapping(typeName = "Book", field = "holdingMember")
//    public Member holdingMember(Book book) {
//        if (!props.enabled()) return book.getHoldingMember(); // legacy
//        return loanService.findActiveForBook(book.getBookId())
//                .map(BookLoan::getHolder)
//                .orElse(book.getHoldingMember()); // if no active loan, still show underlying holder
//    }

    @SchemaMapping(typeName = "Book", field = "status")
    public BookStatus status(Book book) {
        //if (!props.enabled()) return book.(); // legacy
        return loanService.findActiveForBook(book.getBookId())
                .map(l -> switch (l.getStatus()) {
                    case REQUESTED        -> BookStatus.REQUESTED;
                    case HANDED_OVER,
                         RETURN_REQUESTED -> BookStatus.BORROWED;
                    default               -> BookStatus.AVAILABLE;
                })
                .orElse(BookStatus.AVAILABLE);
    }
}

