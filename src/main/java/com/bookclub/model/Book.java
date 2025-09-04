package com.bookclub.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "book")
@AllArgsConstructor @Builder @Getter @Setter
public class Book {

    @Id
    //@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id", length = 64, nullable = false, updatable = false)
    @NotBlank(message = "Book ID is required")
    private String bookId;

    @Column(name = "book_name", nullable = false, columnDefinition = "text")
    private String bookName;

    @Column(name = "book_descr", columnDefinition = "text")
    private String bookDescription;

    @Column(name = "author_name", columnDefinition = "text")
    private String authorName;




    // Example relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", foreignKey = @ForeignKey(name = "fk_book_owner"))
    private Member owner;

    //@ManyToOne(fetch = FetchType.LAZY)
    //@JoinColumn(name = "borrower_id", foreignKey = @ForeignKey(name = "fk_book_borrower"))




    //private Member borrower;

    //@ManyToOne(fetch = FetchType.LAZY)
    //@JoinColumn(name = "holding_member_id", foreignKey = @ForeignKey(name = "fk_book_holding"))
    //private Member holdingMember;

    // ✅ Required no-args constructor
    public Book() {}

    // ✅ All-args constructor (optional)
    public Book(String bookName, String authorName) {
        this.bookName = bookName;
        this.authorName = authorName;
    }

//    // Getters and Setters
//    public String getBookId() {
//        return bookId;
//    }
//
//    public void setBookId(String bookId) {
//        this.bookId = bookId;
//    }
//
//    public String getBookName() {
//        return bookName;
//    }
//
//    public void setBookName(String bookName) {
//        this.bookName = bookName;
//    }
//
//    public String getAuthorName() {
//        return authorName;
//    }
//
//    public void setAuthorName(String authorName) {
//        this.authorName = authorName;
//    }
//
//    public Member getOwner() {
//        return owner;
//    }
//
//    public void setOwner(Member owner) {
//        this.owner = owner;
//    }
//
//    public Member getBorrower() {
//        return borrower;
//    }
//
//    public void setBorrower(Member borrower) {
//        this.borrower = borrower;
//    }
//
//    public Member getHoldingMember() {
//        return holdingMember;
//    }
//
//    public void setHoldingMember(Member holdingMember) {
//        this.holdingMember = holdingMember;
//    }
}
