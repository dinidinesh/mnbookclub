package com.bookclub.controller;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.bookclub.data.Book;
import com.bookclub.repository.BookRepository;

@Controller
@CrossOrigin(origins = "http://localhost:3000")
public class BookQueryController{
    //Controller
    private BookRepository bookRepository;

    public BookQueryController(BookRepository bookRepository){
        this.bookRepository = bookRepository;
    }

     @QueryMapping
    public Iterable<Book> getBooks() {
        return bookRepository.findAll();
    }

    @QueryMapping
    public Book getBookById(@Argument Long id) {
        return bookRepository.findById(id).orElse(null);
    }
}