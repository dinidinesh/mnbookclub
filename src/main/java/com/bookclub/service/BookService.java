package com.bookclub.service;

import com.bookclub.model.Book;
import com.bookclub.repository.BookRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {
    private static final int MAX_LIMIT = 100;

    private final BookRepository repo;

    public BookService(BookRepository repo) {
        this.repo = repo;
    }

    public List<Book> search(String q, Integer offset, Integer limit) {
        int off = (offset == null || offset < 0) ? 0 : offset;
        int lim = (limit == null || limit < 1) ? 20 : Math.min(limit, MAX_LIMIT);
        // Convert offset/limit to a PageRequest page index:
        int page = off / lim;
        return repo.search(q, PageRequest.of(page, lim));
    }
}

