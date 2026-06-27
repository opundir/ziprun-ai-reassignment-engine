package com.example.transactiondemo.account;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String ownerName,
        BigDecimal balance
) {
    static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getOwnerName(), account.getBalance());
    }
}
