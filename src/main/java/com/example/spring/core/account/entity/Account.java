package com.example.spring.core.account.entity;

import com.example.spring.core.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
@Entity

@Table(name = "accounts")

public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    protected Account() {}
    public Account(User owner, BigDecimal balance) {
        validateBalance(balance);
        this.owner = owner;
        this.balance = balance;
    }

    public void withdraw(BigDecimal amount) {
        validateAmount(amount);
        if (balance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }
        balance = balance.subtract(amount);
    }

    public void deposit(BigDecimal amount) {
        validateAmount(amount);
        balance = balance.add(amount);
    }

    private static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    private static void validateBalance(BigDecimal balance) {
        if (balance == null || balance.signum() < 0) {
            throw new IllegalArgumentException("Balance must not be null or negative");
        }
    }
    public Long getId() { return id; }
    public User getOwner() { return owner; }
    public BigDecimal getBalance() { return balance; }

}
