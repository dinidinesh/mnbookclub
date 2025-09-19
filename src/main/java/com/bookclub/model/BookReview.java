package com.bookclub.model;



import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "book_review")
@Getter @Setter
public class BookReview {
    @Id
    @GeneratedValue
    @Column(name = "review_id", columnDefinition = "uuid")
    private UUID reviewId;

    @Column(name = "book_id", length = 64, nullable = false)
    private String bookId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    /** Who currently holds the physical book */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "member_id", insertable = false, updatable = false)
    private Member member;

    @Column(name = "rating")
    private Double rating; // 1..5 or null

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "approved", nullable = false)
    private boolean approved = false;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private OffsetDateTime createdAt = OffsetDateTime.now();

    // getters/setters...
}
