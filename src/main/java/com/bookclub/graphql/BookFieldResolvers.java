package com.bookclub.graphql;

import com.bookclub.dto.AppLoansProps;

import com.bookclub.dto.ReviewStats;
import com.bookclub.model.Book;
import com.bookclub.model.BookLoan;
import com.bookclub.model.Member;
import com.bookclub.repository.BookLoanRepository;
import com.bookclub.service.BookLoanService;
import com.bookclub.service.ReviewService;
import com.bookclub.utils.BookStatus;
import com.bookclub.utils.LoanStatus;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
//import org.springframework.graphql.data.method.annotation.GraphQlController;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


// BookFieldResolvers.java
@Controller
public class BookFieldResolvers {

    private final BookLoanService loanService;
    private final AppLoansProps props;
    private final BookLoanRepository bookLoanRepository;
    private final ReviewService reviewService;

    public BookFieldResolvers(BookLoanService loanService, AppLoansProps props, BookLoanRepository bookLoanRepository, ReviewService reviewService) {
        this.loanService = loanService; this.props = props;
        this.bookLoanRepository = bookLoanRepository;
        this.reviewService = reviewService;
    }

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

    @SchemaMapping(typeName = "Book", field = "reviewStats")
    public ReviewStats reviewStats(Book book) {
        return reviewService.stats(book.getBookId());
    }

//    // BookFieldResolvers.java
//    @BatchMapping(typeName = "Book", field = "holdingMember")
//    @Transactional(readOnly = true)
//    public Map<Book, Member> resolveHoldingMember(List<Book> books) {
//        var byId = books.stream().collect(Collectors.toMap(Book::getBookId, Function.identity()));
//        var active = bookLoanRepository.findActiveByBookIds((List<String>) byId.keySet());              // REQUESTED/HANDED_OVER/RETURN_REQUESTED
//        var lastReceived = bookLoanRepository.findMostRecentReceivedByBookIds((List<String>) byId.keySet());
//        Map<Book, Member> out = new LinkedHashMap<>();
//        for (Book b : books) {
//            var holder = Optional.ofNullable(active.get(b.getBookId()))
//                    .map(BookLoan::getHolder)
//                    .or(() -> Optional.ofNullable(lastReceived.get(b.getBookId())).map(BookLoan::getReceiver))
//                    .orElse(b.getOwner());
//            out.put(b, holder);
//        }
//        return out;
//    }
//
//    @BatchMapping(typeName = "Book", field = "borrower")
//    @Transactional(readOnly = true)
//    public Map<Book, Member> resolveBorrower(List<Book> books) {
//        var byId = books.stream().collect(Collectors.toMap(Book::getBookId, Function.identity()));
//        var active = bookLoanRepository.findActiveByBookIds((List<String>) byId.keySet());
//        Map<Book, Member> out = new LinkedHashMap<>();
//        for (Book b : books) {
//            var loan = active.get(b.getBookId());
//            // Borrower shows only when book is actually out: HANDED_OVER or RETURN_REQUESTED
//            Member borrower = (loan != null && (loan.getStatus() == LoanStatus.HANDED_OVER
//                    || loan.getStatus() == LoanStatus.RETURN_REQUESTED))
//                    ? loan.getRequester()
//                    : null;
//            out.put(b, borrower);
//        }
//        return out;
//    }

}

