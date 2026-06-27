package com.example.transactiondemo.dispatch.service;

public class InvalidDispatchOperationException extends RuntimeException {

    public InvalidDispatchOperationException(String message) {
        super(message);
    }
}
