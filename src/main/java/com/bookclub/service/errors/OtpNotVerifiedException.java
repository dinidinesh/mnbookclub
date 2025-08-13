package com.bookclub.service.errors;

public class OtpNotVerifiedException extends RuntimeException{
    public OtpNotVerifiedException(String msg) { super(msg); }
}
