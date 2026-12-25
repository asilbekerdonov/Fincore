package com.example.spring.core.account.service;

import com.example.spring.core.account.dto.AccountResponse;
import com.example.spring.core.account.entity.Account;
import com.example.spring.core.account.mapper.AccountMapper;
import com.example.spring.core.account.repository.AccountRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional(readOnly = true)
    public AccountResponse getById(Long id, String email) {
        return accounts.findByIdAndOwnerEmail(id, email)
                .map(AccountMapper::toResponse)
                .orElseThrow(EntityNotFoundException::new);
    }
}