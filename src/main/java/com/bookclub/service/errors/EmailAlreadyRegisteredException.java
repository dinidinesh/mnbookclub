package com.bookclub.service.errors;

public class EmailAlreadyRegisteredException extends RuntimeException{
    public EmailAlreadyRegisteredException(String msg) { super(msg); }
}
