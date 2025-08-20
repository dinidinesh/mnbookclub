package com.bookclub.model;

import lombok.Data;

@Data
public class BookForm {
    private String bookId;
    private String bookName;
    private String authorName;
    private String bookDescr;
    private Long ownerId;            // can be null
    private Long holdingMemberId;    // can be null
    private Long borrowerId;         // can be null
}
