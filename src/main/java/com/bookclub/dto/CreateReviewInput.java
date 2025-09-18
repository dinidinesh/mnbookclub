package com.bookclub.dto;

public record CreateReviewInput(String bookId, String userId, String content, Double rating) {}
