package com.bookclub.dto;

import com.bookclub.model.Member;

// matches: type AuthPayload { accessToken: String!, member: Member!, message: String }
public record AuthPayload(String accessToken, Member member, String message) {}
