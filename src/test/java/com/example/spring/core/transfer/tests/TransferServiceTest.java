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
import java.util.UUID;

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
    private Account from;
    private Account to;

    @BeforeEach
    void setUp() {
        transferService = serviceWith("10000.00", true);
    }

    private TransferService serviceWith(String maxAmount, boolean enabled) {
        TransferProperties properties = new TransferProperties(new BigDecimal(maxAmount), enabled);
        return new TransferService(accounts, transfers, auditService, properties, eventPublisher);
    }

    private void stubOwnedAccounts() {
        User owner = mock(User.class);
        when(owner.getEmail()).thenReturn(EMAIL);
        when(owner.getId()).thenReturn(3L);
        from = new Account(owner, new BigDecimal("500.00"));
        to = new Account(owner, new BigDecimal("200.00"));
        when(accounts.findByIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(accounts.findByIdForUpdate(2L)).thenReturn(Optional.of(to));
    }

    private Transfer stubPreviousTransfer(String amount, UUID key) {
        Transfer previous = new Transfer(1L, 2L, new BigDecimal(amount), Status.SUCCESSFUL, 3L, key);
        when(transfers.findByUserIdAndIdempotencyKey(3L, key)).thenReturn(Optional.of(previous));
        return previous;
    }

    private void assertNothingChanged() {
        assertEquals(new BigDecimal("500.00"), from.getBalance());
        assertEquals(new BigDecimal("200.00"), to.getBalance());
        verify(transfers, never()).save(any(Transfer.class));
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldTransferSuccessfullyAndUpdateBalances() {
        stubOwnedAccounts();
        UUID key = UUID.randomUUID();
        when(transfers.save(any(Transfer.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = transferService.transfer(1L, 2L, new BigDecimal("150.00"), EMAIL, key);

        assertTrue(result.created());
        assertEquals(Status.SUCCESSFUL, result.transfer().getStatus());
        assertEquals(new BigDecimal("350.00"), from.getBalance());
        assertEquals(new BigDecimal("350.00"), to.getBalance());
        verify(transfers).findByUserIdAndIdempotencyKey(3L, key);
        verify(transfers).save(any(Transfer.class));
        verify(auditService, atLeastOnce()).log(anyString());
    }

    @Test
    void shouldThrowWhenTransfersDisabled() {
        stubOwnedAccounts();
        TransferService disabled = serviceWith("10000.00", false);

        BusinessRuleConflictException ex = assertThrows(BusinessRuleConflictException.class,
                () -> disabled.transfer(1L, 2L, new BigDecimal("50.00"), EMAIL, UUID.randomUUID()));

        assertEquals("TRANSFERS_DISABLED", ex.getErrorCode());
        assertNothingChanged();
    }

    @Test
    void shouldThrowWhenAmountExceedsMaxLimit() {
        stubOwnedAccounts();

        BusinessRuleConflictException ex = assertThrows(BusinessRuleConflictException.class,
                () -> transferService.transfer(1L, 2L, new BigDecimal("20000.00"), EMAIL, UUID.randomUUID()));

        assertEquals("MAX_AMOUNT_EXCEEDED", ex.getErrorCode());
        assertNothingChanged();
    }

    @Test
    void shouldReturnExistingTransferWhenDisabled() {
        stubOwnedAccounts();
        UUID key = UUID.randomUUID();
        Transfer previous = stubPreviousTransfer("50.00", key);

        var result = serviceWith("10000.00", false)
                .transfer(1L, 2L, new BigDecimal("50.00"), EMAIL, key);

        assertFalse(result.created());
        assertSame(previous, result.transfer());
        assertNothingChanged();
    }

    @Test
    void shouldReturnExistingTransferWhenLimitReduced() {
        stubOwnedAccounts();
        UUID key = UUID.randomUUID();
        Transfer previous = stubPreviousTransfer("500.00", key);

        var result = serviceWith("300.00", true)
                .transfer(1L, 2L, new BigDecimal("500.00"), EMAIL, key);

        assertFalse(result.created());
        assertSame(previous, result.transfer());
        assertNothingChanged();
    }

    @Test
    void shouldThrowConflictWhenIdempotencyKeyReusedWithDifferentParameters() {
        stubOwnedAccounts();
        UUID key = UUID.randomUUID();
        stubPreviousTransfer("50.00", key);

        BusinessRuleConflictException ex = assertThrows(BusinessRuleConflictException.class,
                () -> transferService.transfer(1L, 2L, new BigDecimal("100.00"), EMAIL, key));

        assertEquals("IDEMPOTENCY_KEY_REUSED", ex.getErrorCode());
        assertNothingChanged();
    }
}