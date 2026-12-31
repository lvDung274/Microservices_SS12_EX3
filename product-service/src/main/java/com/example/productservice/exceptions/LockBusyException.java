package com.example.productservice.exceptions;

public class LockBusyException extends RuntimeException {
    public LockBusyException(String message) {
        super(message);
    }
}
