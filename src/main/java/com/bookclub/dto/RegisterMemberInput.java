package com.bookclub.dto;

public record RegisterMemberInput (
    String name,
    String email,
    String phone,
    String city,
    String password)
{}
