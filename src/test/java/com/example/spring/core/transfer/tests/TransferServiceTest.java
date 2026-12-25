package com.example.spring.core.transfer.tests;

import com.example.spring.core.account.entity.Account;
import com.example.spring.core.account.repository.AccountRepository;
import com.example.spring.core.audit.service.AuditService;
import com.example.spring.core.config.TransferProperties;
import com.example.spring.core.shared.exception.BusinessRuleConflictException;
import com.example.spring.core.transfer.entity.Status;
import com.example.spring.core.transfer.entity.Transfer;
import com.example.spring.core.transfer.repository.TransferRepository;
import com.example.spring.core.transfer.service.TransferService;
import com.example.spring.core.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    private static final String EMAIL = "owner@example.com";

    @Mock
    private AccountRepository accounts;

    @Mock
    private TransferRepository transfers;

    @Mock
    private AuditService auditService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private TransferService transferService;

    @BeforeEach
    void setUp() {
        TransferProperties properties = new TransferProperties(new BigDecimal("10000.00"), true);
        transferService = new TransferService(accounts, transfers, auditService, properties, eventPublisher);
    }

    @Test
    void shouldTransferSuccessfullyAndUpdateBalances() {
        User owner = mock(User.class);
        when(owner.getEmail()).thenReturn(EMAIL);
        Account from = new Account(owner, new BigDecimal("500.00"));
        Account to = new Account(owner, new BigDecimal("200.00"));

        when(accounts.findByIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(accounts.findByIdForUpdate(2L)).thenReturn(Optional.of(to));
        when(transfers.save(any(Transfer.class))).thenAnswer(inv -> inv.getArgument(0));

        Transfer result = transferService.transfer(1L, 2L, new BigDecimal("150.00"), EMAIL);

        assertEquals(Status.SUCCESSFUL, result.getStatus());
        assertEquals(new BigDecimal("350.00"), from.getBalance());
        assertEquals(new BigDecimal("350.00"), to.getBalance());
        verify(transfers).save(any(Transfer.class));
        verify(auditService, atLeastOnce()).log(anyString());
    }

    @Test
    void shouldThrowWhenTransfersDisabled() {
        TransferProperties disabled = new TransferProperties(new BigDecimal("10000.00"), false);
        TransferService service = new TransferService(accounts, transfers, auditService, disabled, eventPublisher);

        assertThrows(BusinessRuleConflictException.class,
                () -> service.transfer(1L, 2L, new BigDecimal("50.00"), EMAIL));

        verifyNoInteractions(accounts, transfers, auditService);
    }

    @Test
    void shouldThrowWhenAmountExceedsMaxLimit() {
        assertThrows(BusinessRuleConflictException.class,
                () -> transferService.transfer(1L, 2L, new BigDecimal("20000.00"), EMAIL));

        verifyNoInteractions(accounts, transfers, auditService);
    }
}