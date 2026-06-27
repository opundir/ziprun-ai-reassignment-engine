package com.example.transactiondemo.account;

public record TransferResponse(
        AccountResponse fromAccount,
        AccountResponse toAccount
) {
}
