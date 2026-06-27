package com.example.transactiondemo.dispatch.routing;

public class NoAvailableAgentException extends RuntimeException {

    public NoAvailableAgentException(String message) {
        super(message);
    }
}
