package com.bookclub.dto;

import lombok.Getter;
import lombok.Setter;


public record UpdateBookInput (
    String bookId,
    String bookName,
    String authorName,
    String bookDescr,
    String ownerId,
    String holdingMemberId,
    String borrowerId
    // getters/setters…
){}
