package com.example.spring.core.transfer.service;

import com.example.spring.core.account.entity.Account;
import com.example.spring.core.account.repository.AccountRepository;
import com.example.spring.core.audit.service.AuditService;
import com.example.spring.core.config.TransferProperties;
import com.example.spring.core.shared.exception.BusinessRuleConflictException;
import com.example.spring.core.transfer.entity.Status;
import com.example.spring.core.transfer.entity.Transfer;
import com.example.spring.core.transfer.event.TransferCompletedEvent;
import com.example.spring.core.transfer.repository.TransferRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Service
public class TransferService {
    private final TransferProperties properties;
    private final AccountRepository accounts;
    private final TransferRepository transfers;
    private final AuditService audit;
    private final ApplicationEventPublisher eventPublisher;
    public TransferService(
            AccountRepository accounts,
            TransferRepository transfers,
            AuditService audit,
            TransferProperties properties,
            ApplicationEventPublisher eventPublisher

    ) {
        this.properties = properties;
        this.accounts = accounts;
        this.transfers = transfers;
        this.audit = audit;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Transfer transfer(long fromId, long toId, BigDecimal amount, String email) {
        if (!properties.enabled()) {
            throw BusinessRuleConflictException.transfersDisabled();
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (properties.maxAmount() != null && amount.compareTo(properties.maxAmount()) > 0) {
            throw BusinessRuleConflictException.maxAmountExceeded(properties.maxAmount(), amount);
        }
        if (fromId == toId) {
            throw BusinessRuleConflictException.sameAccount(fromId);
        }
        audit.log("transfer started: " + fromId + " --> " + toId + ", amount=" + amount);

        long firstId = Math.min(fromId, toId);
        long secondId = Math.max(fromId, toId);

        Account firstAccount = accounts.findByIdForUpdate(firstId)
                .orElseThrow(() -> new EntityNotFoundException("Account not found: " + firstId));
        Account secondAccount = accounts.findByIdForUpdate(secondId)
                .orElseThrow(() -> new EntityNotFoundException("Account not found: " + secondId));

        Account from = (fromId == firstId) ? firstAccount : secondAccount;
        Account to = (toId == firstId) ? firstAccount : secondAccount;

        // перевести можно только со своего счёта
        if (!from.getOwner().getEmail().equals(email)) {
            throw new EntityNotFoundException("Account not found: " + fromId);
        }

        try {
            from.withdraw(amount);
        } catch (IllegalStateException ex) {
            throw BusinessRuleConflictException.insufficientFunds(
                    from.getId(), from.getBalance(), amount);
        }
        to.deposit(amount);

        Transfer saved = transfers.save(new Transfer(fromId, toId, amount, Status.SUCCESSFUL));
        eventPublisher.publishEvent(new TransferCompletedEvent(
                saved.getId(), fromId, toId, amount, Instant.now()));
        return saved;
    }

    @Transactional(readOnly = true)
    public Transfer getById(Long id, String email) {
        Transfer transfer = transfers.findById(id).orElseThrow(EntityNotFoundException::new);

        // видят отправитель и получатель
        if (!accounts.existsByIdAndOwnerEmail(transfer.getFromAccountId(), email)
                && !accounts.existsByIdAndOwnerEmail(transfer.getToAccountId(), email)) {
            throw new EntityNotFoundException();
        }
        return transfer;
    }

    @Transactional(readOnly = true)
    public Page<Transfer> getHistory(Long accountId, Status status, BigDecimal minAmount,
                                     Pageable pageable, String email) {
        if (!accounts.existsByIdAndOwnerEmail(accountId, email)) {
            throw new EntityNotFoundException("Account not found: " + accountId);
        }
        if (minAmount != null && minAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount cannot equals to 0 or less!");
        }
        Specification<Transfer> spec = Specification
                .where(TransferRepository.byAccountId(accountId))
                .and(TransferRepository.amountGreaterThanOrEqual(minAmount))
                .and(TransferRepository.hasStatus(status));
        return transfers.findAll(spec, pageable);
    }
}