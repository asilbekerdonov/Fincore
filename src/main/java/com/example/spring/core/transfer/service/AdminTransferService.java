package com.example.spring.core.transfer.service;

import com.example.spring.core.transfer.dto.TransferStatisticsResponse;
import com.example.spring.core.transfer.entity.Status;
import com.example.spring.core.transfer.entity.Transfer;
import com.example.spring.core.transfer.repository.TransferRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@PreAuthorize("hasRole('ADMIN')")
public class AdminTransferService {

    private final TransferRepository transfers;

    public AdminTransferService(TransferRepository transfers) {
        this.transfers = transfers;
    }

    @Transactional(readOnly = true)
    public Page<Transfer> getAll(Status status, BigDecimal minAmount, Pageable pageable) {
        TransferSort.validate(pageable.getSort());
        if (minAmount != null && minAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("minAmount must be greater than zero");
        }
        Specification<Transfer> spec = Specification
                .where(TransferRepository.hasStatus(status))
                .and(TransferRepository.amountGreaterThanOrEqual(minAmount));
        return transfers.findAll(spec, pageable);
    }
    @Transactional(readOnly = true)
    public TransferStatisticsResponse getStatistics() {
        return transfers.getStatistics();
    }
}