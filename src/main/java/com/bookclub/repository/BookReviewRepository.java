package com.bookclub.repository;


import com.bookclub.model.BookReview;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface BookReviewRepository extends JpaRepository<BookReview, UUID> {

    List<BookReview> findByBookIdAndApprovedOrderByCreatedAtDesc(String bookId, boolean approved);

    @Query("select count(r) from BookReview r where r.bookId = :bookId and r.approved = true")
    long countApprovedByBookId(@Param("bookId") String bookId);

    @Query("select coalesce(avg(r.rating), 0) from BookReview r where r.bookId = :bookId and r.approved = true and r.rating is not null")
    Double avgApprovedRating(@Param("bookId") String bookId);
}

