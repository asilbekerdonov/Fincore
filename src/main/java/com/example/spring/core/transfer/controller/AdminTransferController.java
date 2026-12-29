package com.example.spring.core.transfer.controller;

import com.example.spring.core.transfer.dto.TransferResponse;
import com.example.spring.core.transfer.entity.Status;
import com.example.spring.core.transfer.mapper.TransferMapper;
import com.example.spring.core.transfer.dto.TransferStatisticsResponse;
import com.example.spring.core.transfer.service.AdminTransferService;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/admin/transfers")
public class AdminTransferController {

    private final AdminTransferService adminTransferService;

    public AdminTransferController(AdminTransferService adminTransferService) {
        this.adminTransferService = adminTransferService;
    }

    @Operation(summary = "Get all transfers (ADMIN only)")
    @GetMapping
    public Page<TransferResponse> getAll(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) BigDecimal minAmount,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {


        return adminTransferService.getAll(status, minAmount, pageable)
                .map(TransferMapper::toResponse);
    }
    @Operation(summary = "Get transfer statistics (ADMIN only)")
    @GetMapping("/statistics")
    public TransferStatisticsResponse getStatistics() {
        return adminTransferService.getStatistics();
    }
}