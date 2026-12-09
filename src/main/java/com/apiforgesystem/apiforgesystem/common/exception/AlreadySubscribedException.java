package com.apiforgesystem.apiforgesystem.common.exception;

public class AlreadySubscribedException extends RuntimeException {

    public AlreadySubscribedException(String message) {
        super(message);
    }
}