package com.bookclub.dto;

public record UpdateBookInput (
        String bookId,
        String bookName,
        String authorName,
        String bookDescr,
        String ownerId,
        String holdingMemberId,
        String borrowerId
) {}