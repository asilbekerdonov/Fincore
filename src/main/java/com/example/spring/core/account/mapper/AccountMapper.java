package com.example.spring.core.account.mapper;

import com.example.spring.core.account.entity.Account;
import com.example.spring.core.account.dto.AccountResponse;


public class AccountMapper {
    public AccountMapper() {}

    public static AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getOwner().getId(),
                account.getBalance()
        );
    }
}
