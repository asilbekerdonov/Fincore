package com.example.spring.core.account.repository;

import com.example.spring.core.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;



import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);

    Optional<Account> findByIdAndOwnerEmail(Long id, String email);
    boolean existsByIdAndOwnerEmail(Long id, String email);
}