package com.bookclub.controller;

import com.bookclub.dto.CreateBookInput;
import com.bookclub.dto.UpdateBookInput;
import com.bookclub.model.AuthorCount;
import com.bookclub.model.Book;
import com.bookclub.model.BookLoan;
import com.bookclub.model.Member;
import com.bookclub.repository.BookLoanRepository;
import com.bookclub.repository.BookRepository;
import com.bookclub.repository.MemberRepository;
import com.bookclub.service.BookService;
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
    private final BookService service;

    @PersistenceContext
    private EntityManager em;

    public BookGraphQLController(
            BookRepository bookRepository,
            MemberRepository memberRepository,
            BookLoanRepository bookLoanRepository, BookService service
    ) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.bookLoanRepository = bookLoanRepository;
        this.service = service;
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Long.class, new CustomNumberEditor(Long.class, true));
    }

    // -------------------------
    // Queries
    // -------------------------
    @QueryMapping
    public Iterable<Book> getBooks_old() {
        return bookRepository.findAllWithOwnerAndHolder(); // owner fetched; holder/borrower resolved via schema mappings
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public List<Book> getBooks() {
        System.out.println("Fetching all books with owners");
        return bookRepository.findAllWithOwner();
    }

    @QueryMapping
    public Book getBook(@Argument String bookId) {
        System.out.println("Fetching book with id " + bookId);
        return bookRepository.findById(bookId).orElse(null);
    }

    @QueryMapping
    public List<String> authors() {
        return bookRepository.findDistinctAuthorNames();
    }

    // -------------------------
    // Field resolvers (computed from active loan)
    // -------------------------
    private static final List<LoanStatus> ACTIVE_STATUSES = List.of(LoanStatus.HANDED_OVER, LoanStatus.RETURN_REQUESTED);

    @SchemaMapping(typeName = "Book", field = "holdingMember")
    public Member resolveHoldingMember(Book book) {
        System.out.println("Resolving holdingMember for book " + book.getBookId());
        return findActiveLoan(book.getBookId()).map(BookLoan::getHolder).orElse(null);
    }

    @SchemaMapping(typeName = "Book", field = "borrower")
    public Member resolveBorrower(Book book) {
        System.out.println("Resolving borrower for book " + book.getBookId());
        return findActiveLoan(book.getBookId()).map(BookLoan::getRequester).orElse(null);
    }

    private Optional<BookLoan> findActiveLoan(String bookId) {
        try {
            System.out.println("Finding active loan for book " + bookId);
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
        //upsertOrClearActiveLoan(saved, input.holdingMemberId(), input.borrowerId());
        seedLoanOnCreate(saved, input.holdingMemberId());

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
        //upsertOrClearActiveLoan(updated, input.holdingMemberId(), input.borrowerId());
        reconcileOnUpdate(updated, input.holdingMemberId(), input.borrowerId());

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



    /** Resolve a Member or return null when id is null/blank. Throws if id is non-blank but not found. */
    private Member findMemberOrNull(String id) {
        if (id == null || id.isBlank()) return null;
        Long mid = Long.valueOf(id);
        return memberRepository.findById(mid)
                .orElseThrow(() -> new IllegalArgumentException("Invalid memberId: " + id));
    }

    /**
     * CREATE flow:
     * Always create a RECEIVED snapshot so the system shows a current holder.
     * If a holding member is provided, they become the holder; else fall back to owner.
     * Borrower is intentionally ignored during CREATE (requirement).
     */
    private void seedLoanOnCreate(Book book, String holdingMemberId) {
        Member holder = findMemberOrNull(holdingMemberId);
        if (holder == null) holder = book.getOwner(); // fallback

        BookLoan snapshot = new BookLoan();
        snapshot.setBook(book);
        //snapshot.setRequester(holder);   // safe placeholder to satisfy non-null if needed
        snapshot.setHolder(holder);
        //snapshot.setReceiver(holder);
        snapshot.setStatus(LoanStatus.HANDED_OVER);

        bookLoanRepository.save(snapshot);
    }

    /**
     * UPDATE flow:
     * - If borrowerId present -> upsert active loan with HANDED_OVER and make borrower the holder.
     * - If borrowerId absent and holdingMemberId present:
     *     - If an active loan exists, close it as RECEIVED to that member.
     *     - If no active loan exists, create a RECEIVED snapshot to that member.
     * - If both absent -> do nothing.
     */
    private void reconcileOnUpdate(Book book, String holdingMemberId, String borrowerId) {
        //System.out.println("Reconciling book " + book.getBookId() + " with holdingMemberId=" + holdingMemberId + " and borrowerId=" + borrowerId);
        Member chosenHolder = findMemberOrNull(holdingMemberId);
        Member borrower     = findMemberOrNull(borrowerId);

        Optional<BookLoan> activeOpt = findActiveLoan(book.getBookId());

        // Case A: borrower selected -> hand over (HANDED_OVER) and borrower becomes holder
        if (borrower != null) {
            //System.out.println("Case A: borrower selected -> hand over (HANDED_OVER) and borrower becomes holder");
            BookLoan loan = activeOpt.orElseGet(() -> {
                BookLoan nl = new BookLoan();
                nl.setBook(book);
                return nl;
            });
            loan.setRequester(borrower);
            //loan.setHolder(borrower);                 // borrower now holds it
            loan.setReceiver(borrower);               // for legacy consistency
            loan.setStatus(LoanStatus.HANDED_OVER);
            bookLoanRepository.save(loan);
            return;
        }     // Case B: no borrower selected, but holder chosen -> ensure current holder is recorded as RECEIVED
        if (chosenHolder != null && borrower == null) {
            //System.out.println("Case B: no borrower selected, but holder chosen -> ensure current holder is recorded as RECEIVED");
            if (activeOpt.isPresent()) {
                BookLoan active = activeOpt.get();
                active.setStatus(LoanStatus.RECEIVED);
                active.setReceiver(null);
                active.setHolder(chosenHolder);      // update who now holds it
                bookLoanRepository.save(active);
            } else {
                System.out.println("Creating new RECEIVED snapshot for holder " + chosenHolder.getId());
                BookLoan snapshot = new BookLoan();
                snapshot.setBook(book);
                //snapshot.setRequester(chosenHolder);
                snapshot.setHolder(chosenHolder);
                snapshot.setReceiver(null);
                snapshot.setStatus(LoanStatus.RECEIVED);
                bookLoanRepository.save(snapshot);
            }
            return;
        }

        // Case C: nothing provided -> leave as-is
    }

    @QueryMapping
    public List<Book> searchBooks(@Argument String q,
                                  @Argument Integer offset,
                                  @Argument Integer limit) {
        return service.search(q, offset, limit);
    }

    @QueryMapping
    public List<AuthorCount> authorsWithCounts() {
        return bookRepository.findAuthorCounts()
                .stream()
                .map(p -> new AuthorCount(p.getAuthorName(), (int) p.getBookCount()))
                .toList();
        // For case-insensitive/native version, call findAuthorCountsCI() instead.
    }

    @QueryMapping
    public List<Book> findByAuthorNameIgnoreCase(@Argument String authorName) {
        return bookRepository.findByAuthorNameIgnoreCase(authorName);
    }

}