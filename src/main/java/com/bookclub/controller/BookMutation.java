package com.bookclub.controller;

import com.bookclub.dto.CreateBookInput;
import com.bookclub.model.Book;
import com.bookclub.repository.BookRepository;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

@Controller
public class BookMutation {
    private final BookRepository repo;

    public BookMutation(BookRepository repo) {
        this.repo = repo;
    }

//    @MutationMapping
//    public Book createBook(CreateBookInput input) {
//        Book saved = repo.save(
//                Book.builder()
//                        .bookName(input.bookName())
//                        .authorName(input.authorName())
//                        .bookDescription(input.bookDescr())
//                        .build()
//        );
//        return saved;
//    }
}
