package com.bookclub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookclub.model.Book;

public interface BookRepository extends JpaRepository<Book, String>{

}