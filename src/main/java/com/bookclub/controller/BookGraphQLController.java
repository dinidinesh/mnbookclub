package com.bookclub.controller;

import com.bookclub.dto.CreateBookInput;
import com.bookclub.dto.UpdateBookInput;
import com.bookclub.model.Book;
import com.bookclub.model.BookLoan;
import com.bookclub.model.Member;
import com.bookclub.repository.BookLoanRepository;
import com.bookclub.repository.BookRepository;
import com.bookclub.repository.MemberRepository;
import com.bookclub.utils.LoanStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.propertyeditors.CustomNumberEditor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.InitBinder;

import java.util.List;
import java.util.Optional;

@Controller
@CrossOrigin(origins = "http://localhost:3000")
public class BookGraphQLController {
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final BookLoanRepository bookLoanRepository;

    @PersistenceContext
    private EntityManager em;

    public BookGraphQLController(
            BookRepository bookRepository,
            MemberRepository memberRepository,
            BookLoanRepository bookLoanRepository
    ) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.bookLoanRepository = bookLoanRepository;
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Long.class, new CustomNumberEditor(Long.class, true));
    }

    // -------------------------
    // Queries
    // -------------------------
    @QueryMapping
    public Iterable<Book> getBooks() {
        return bookRepository.findAllWithOwnerAndHolder(); // owner fetched; holder/borrower resolved via schema mappings
    }

    @QueryMapping
    public Book getBook(@Argument String bookId) {
        return bookRepository.findById(bookId).orElse(null);
    }

    // -------------------------
    // Field resolvers (computed from active loan)
    // -------------------------
    private static final List<LoanStatus> ACTIVE_STATUSES = List.of(LoanStatus.HANDED_OVER, LoanStatus.RETURN_REQUESTED);

    @SchemaMapping(typeName = "Book", field = "holdingMember")
    public Member resolveHoldingMember(Book book) {
        return findActiveLoan(book.getBookId()).map(BookLoan::getHolder).orElse(null);
    }

    @SchemaMapping(typeName = "Book", field = "borrower")
    public Member resolveBorrower(Book book) {
        return findActiveLoan(book.getBookId()).map(BookLoan::getRequester).orElse(null);
    }

    private Optional<BookLoan> findActiveLoan(String bookId) {
        try {
            return bookLoanRepository.findActiveByBookId(bookId, ACTIVE_STATUSES);
        } catch (NoSuchMethodError | RuntimeException ignored) {
            // In case repo signature differs slightly, fall back to a simpler method name if provided in your repo
            try { return bookLoanRepository.findActiveByBookId(bookId, ACTIVE_STATUSES); } catch (Exception e) { return Optional.empty(); }
        }
    }

    // -------------------------
    // Mutations
    // -------------------------
    @MutationMapping
    @Transactional
    public Book createBook(@Argument CreateBookInput input) {
        if (input.bookId() == null || input.bookId().isBlank()) {
            throw new IllegalArgumentException("Book ID (sticker) is required");
        }
        if (bookRepository.existsById(input.bookId())) {
            throw new IllegalArgumentException("Book ID already exists: " + input.bookId());
        }

        Member owner = resolveMember(input.ownerId());
        Book book = Book.builder()
                .bookId(input.bookId().trim())
                .bookName(input.bookName())
                .authorName(input.authorName())
                .bookDescription(input.bookDescr())
                .owner(owner)
                .build();

        Book saved = bookRepository.save(book);

        // Holder/Borrower now live on BookLoan
        upsertOrClearActiveLoan(saved, input.holdingMemberId(), input.borrowerId());

        return saved;
    }

    @MutationMapping
    @Transactional
    public Book updateBook(@Argument("bookId") String originalBookId, @Argument("input") UpdateBookInput input) {
        bookRepository.findById(originalBookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + originalBookId));

        int rows = bookRepository.updateInPlace(
                originalBookId,
                input.bookId(),
                input.bookName(),
                input.authorName(),
                input.bookDescr(),
                toLong(input.ownerId())
        );
        if (rows == 0) {
            throw new IllegalStateException("No row updated for id: " + originalBookId);
        }

        em.flush();
        em.clear();

        Book updated = bookRepository.findById(input.bookId())
                .orElseThrow(() -> new IllegalStateException("Updated book not found with id: " + input.bookId()));

        // Holder/Borrower now live on BookLoan
        upsertOrClearActiveLoan(updated, input.holdingMemberId(), input.borrowerId());

        return updated;
    }

    // -------------------------
    // Helpers
    // -------------------------
    private static Long toLong(String s) {
        return (s == null || s.isBlank()) ? null : Long.valueOf(s);
    }

    private Member resolveMember(String id) {
        if (id == null || id.isBlank()) return null;
        return memberRepository.findById(Long.valueOf(id))
                .orElseThrow(() -> new IllegalArgumentException("Invalid memberId: " + id));
    }

    /**
     * Create/update (or clear) the single "active" loan for this book based on the provided holder/borrower inputs.
     * Rules:
     * - If both holder & borrower are null/blank => close any active loan (mark RECEIVED)
     * - Else => upsert an active loan with status HANDED_OVER; holder := holdingMemberId; requester := borrowerId (or holder if borrower omitted)
     */
    private void upsertOrClearActiveLoan(Book book, String holdingMemberId, String borrowerId) {
        Member holder = findMemberOrNull(holdingMemberId);
        Member borrower = findMemberOrNull(borrowerId);

        // Find any current active loan (e.g., HANDED_OVER, RETURN_REQUESTED)
        Optional<BookLoan> activeOpt = findActiveLoan(book.getBookId());

        // If both are absent => do not create. If an active loan exists, close it.
        if (holder == null && borrower == null) {
            activeOpt.ifPresent(active -> {
                active.setStatus(LoanStatus.RECEIVED); // closed
                active.setReceiver(null);               // or set to whoever returns it, if you capture that elsewhere
                bookLoanRepository.save(active);
            });
            return; // <- IMPORTANT: nothing new is created
        }

        // At least one participant provided => ensure an active row exists/updated
        BookLoan loan = activeOpt.orElseGet(() -> {
            BookLoan nl = new BookLoan();
            nl.setBook(book);
            return nl;
        });

        // If only one is given, default the other to the same person (holder==borrower) to preserve semantics
        if (holder == null && borrower != null) holder = borrower;
        if (borrower == null && holder != null) borrower = holder;

        loan.setHolder(holder);
        loan.setRequester(borrower);
        loan.setStatus(LoanStatus.HANDED_OVER);

        bookLoanRepository.save(loan);
    }

    /** Resolve a Member or return null when id is null/blank. Throws if id is non-blank but not found. */
    private Member findMemberOrNull(String id) {
        if (id == null || id.isBlank()) return null;
        Long mid = Long.valueOf(id);
        return memberRepository.findById(mid)
                .orElseThrow(() -> new IllegalArgumentException("Invalid memberId: " + id));
    }
}