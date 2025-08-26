package com.bookclub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookclub.model.Book;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, String>{

    @Modifying
    @Query(value = """
        UPDATE book
        SET book_id = :newId,
            book_name = :bookName,
            author_name = :authorName,
            -- adjust the column name below if your column is different
            book_descr = :bookDescription,
            owner_id = :ownerId,
            holding_member_id = :holdingMemberId,
            borrower_id = :borrowerId
        WHERE book_id = :oldId
        """, nativeQuery = true)
    int updateInPlace(
            @Param("oldId") String oldId,
            @Param("newId") String newId,
            @Param("bookName") String bookName,
            @Param("authorName") String authorName,
            @Param("bookDescription") String bookDescription,
            @Param("ownerId") Long ownerId,
            @Param("holdingMemberId") Long holdingMemberId,
            @Param("borrowerId") Long borrowerId
    );
}