package com.bookclub.dto;

public record RegisterMemberInput (
    String memberName,
    String email,
    String phone,
    String address1,
    String address2,
    String city,
    String zipCode,
    String password)
{}
