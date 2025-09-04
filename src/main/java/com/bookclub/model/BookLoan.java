package com.bookclub.model;

import com.bookclub.utils.LoanStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

// Loan.java
@Entity
@Table(name = "book_loan")
@Getter
@Setter

public class BookLoan {

    @Id
    @org.hibernate.annotations.UuidGenerator
    @Column(name = "loan_id", columnDefinition = "uuid")
    private UUID loanId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id")
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "requester_id")
    private Member requester;

    /** Who currently holds the physical book */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "holder_id")
    private Member holder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id")
    private Member receiver;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private LoanStatus status;

    @Column(name = "requested_at", nullable = true)
    private OffsetDateTime requestedAt;

    @Column(name = "handed_over_at")
    private OffsetDateTime handedOverAt;

    @Column(name = "due_at")
    private OffsetDateTime dueAt;

    @Column(name = "returned_at")
    private OffsetDateTime returnedAt;

    @Version
    private Integer version;

    // getters/setters/constructors…
}

