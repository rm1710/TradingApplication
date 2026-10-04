package com.trading.exceptions;

@SuppressWarnings("serial")
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}