package com.bookclub.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
//@Data
@Table(name="BOOK")
//@AllArgsConstructor
@Getter
@Setter
public class Book{

    /* type Book{
    book_id: ID!
    book_name: String!
    owner_id: Int!
    book_descr: String!
    borrower_id: Int!
    holding_member_id: Int!
    autohor_name: String!
    }*/

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="BOOK_ID")
    private Long book_id;

    @Column(name="BOOK_NAME")
    private String book_name;

    @Column(name="BOOK_DESCR")
    private String book_descr;

    @Column(name="AUTHOR_NAME")
    private String author_name;

    @ManyToOne
    @JoinColumn(name = "owner", referencedColumnName = "member_id")
    private Member owner;

     @ManyToOne
    @JoinColumn(name = "borrower", referencedColumnName = "member_id")
    private Member borrower;

   @ManyToOne
    @JoinColumn(name = "holding_member_id", referencedColumnName = "member_id", nullable = false)
    private Member holding_member;

   
}

