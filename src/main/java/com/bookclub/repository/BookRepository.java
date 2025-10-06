package com.bookclub.repository;

import com.bookclub.model.AuthorCountProjection;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.bookclub.model.Book;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, String> {

    @Modifying
    @Query(value = """
        UPDATE book
        SET book_id = :newId,
            book_name = :bookName,
            author_name = :authorName,
            book_descr = :bookDescription,
            owner_id = :ownerId
        WHERE book_id = :oldId
        """, nativeQuery = true)
    int updateInPlace(
            @Param("oldId") String oldId,
            @Param("newId") String newId,
            @Param("bookName") String bookName,
            @Param("authorName") String authorName,
            @Param("bookDescription") String bookDescription,
            @Param("ownerId") Long ownerId
    );

    @Query("""
    select distinct b
    from Book b
    left join fetch b.owner o
    """)
    List<Book> findAllWithOwnerAndHolder();

    @Query("""
    select distinct b
    from Book b
    left join fetch b.owner o
    where b.bookId in :ids
    """)
    List<Book> findAllWithOwnerAndHolderByIds(@Param("ids") Collection<String> ids);

    // BookRepository.java
    @Query("""
  select b
  from Book b
  left join fetch b.owner
""")
    List<Book> findAllWithOwner();

    @Query("""
        SELECT b FROM Book b
        WHERE (:q IS NULL OR :q = '' OR
              LOWER(b.bookId)    LIKE LOWER(CONCAT('%', :q, '%')) OR
              LOWER(b.bookName)  LIKE LOWER(CONCAT('%', :q, '%')) OR
              LOWER(b.authorName)LIKE LOWER(CONCAT('%', :q, '%'))
        )
        ORDER BY b.bookName ASC
    """)
    List<Book> search(@Param("q") String q, Pageable pageable);

    //Query to find books by author's name
    @Query("""
        SELECT b FROM Book b
        WHERE LOWER(b.authorName) LIKE LOWER(CONCAT('%', :authorName, '%'))
        ORDER BY b.bookName ASC
    """)
    List<Book> findByAuthorNameIgnoreCase(@Param("authorName") String authorName);

    //Query to find distinct authro names
    @Query("""
        SELECT DISTINCT b.authorName FROM Book b
        ORDER BY b.authorName ASC
    """)
    List<String> findDistinctAuthorNames();

    boolean existsByBookId(String bookId);

    @Query("""
      select trim(b.authorName) as authorName,
             count(b)            as bookCount
      from Book b
      where b.authorName is not null and trim(b.authorName) <> ''
      group by trim(b.authorName)
      having count(b) >= 3
      order by trim(b.authorName) asc
    """)
    List<AuthorCountProjection> findAuthorCounts();
}