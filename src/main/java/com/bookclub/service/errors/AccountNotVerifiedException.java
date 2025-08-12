package com.bookclub.service.errors;

public class AccountNotVerifiedException extends RuntimeException {
    public AccountNotVerifiedException(String msg) { super(msg); }
}
