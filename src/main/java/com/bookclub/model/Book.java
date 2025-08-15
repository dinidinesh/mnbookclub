package com.bookclub.model;

import jakarta.persistence.*;

@Entity
@Table(name = "book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id")
    private String bookId;

    @Column(name = "book_name")
    private String bookName;

    @Column(name = "book_descr",  columnDefinition = "TEXT")
    private String bookDescription;

    @Column(name = "author_name")
    private String authorName;




    // Example relationships
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private Member owner;

    @ManyToOne
    @JoinColumn(name = "borrower_id")
    private Member borrower;

    @ManyToOne
    @JoinColumn(name = "holding_member_id")
    private Member holdingMember;

    // ✅ Required no-args constructor
    public Book() {}

    // ✅ All-args constructor (optional)
    public Book(String bookName, String authorName) {
        this.bookName = bookName;
        this.authorName = authorName;
    }

    // Getters and Setters
    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getBookName() {
        return bookName;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public Member getOwner() {
        return owner;
    }

    public void setOwner(Member owner) {
        this.owner = owner;
    }

    public Member getBorrower() {
        return borrower;
    }

    public void setBorrower(Member borrower) {
        this.borrower = borrower;
    }

    public Member getHoldingMember() {
        return holdingMember;
    }

    public void setHoldingMember(Member holdingMember) {
        this.holdingMember = holdingMember;
    }
}
