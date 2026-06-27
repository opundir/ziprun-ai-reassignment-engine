package com.example.transactiondemo.common;

import com.example.transactiondemo.account.AccountNotFoundException;
import com.example.transactiondemo.account.InsufficientBalanceException;
import com.example.transactiondemo.account.InvalidTransferException;
import com.example.transactiondemo.dispatch.routing.NoAvailableAgentException;
import com.example.transactiondemo.dispatch.service.DispatchResourceNotFoundException;
import com.example.transactiondemo.dispatch.service.InvalidDispatchOperationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleAccountNotFound(AccountNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, List.of(ex.getMessage()));
    }

    @ExceptionHandler(DispatchResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleDispatchResourceNotFound(DispatchResourceNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, List.of(ex.getMessage()));
    }

    @ExceptionHandler({
            InsufficientBalanceException.class,
            InvalidTransferException.class,
            InvalidDispatchOperationException.class,
            NoAvailableAgentException.class
    })
    public ResponseEntity<ApiErrorResponse> handleBadRequest(RuntimeException ex) {
        return buildError(HttpStatus.BAD_REQUEST, List.of(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<String> messages = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();

        return buildError(HttpStatus.BAD_REQUEST, messages);
    }

    private ResponseEntity<ApiErrorResponse> buildError(HttpStatus status, List<String> messages) {
        ApiErrorResponse response = new ApiErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                messages
        );
        return ResponseEntity.status(status).body(response);
    }
}
