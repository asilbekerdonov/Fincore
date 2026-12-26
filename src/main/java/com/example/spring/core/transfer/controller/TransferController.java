package com.example.spring.core.transfer.controller;

import com.example.spring.core.account.dto.AccountResponse;
import com.example.spring.core.account.entity.Account;
import com.example.spring.core.account.mapper.AccountMapper;
import com.example.spring.core.transfer.entity.Status;
import com.example.spring.core.transfer.entity.Transfer;
import com.example.spring.core.transfer.mapper.TransferMapper;
import com.example.spring.core.transfer.dto.TransferRequest;
import com.example.spring.core.transfer.dto.TransferResponse;
import com.example.spring.core.transfer.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;


//@Operation(summary = "Create transfer")
@ApiResponses({
        @ApiResponse(responseCode = "201", description = "Transfer completed"),
        @ApiResponse(responseCode = "400", description = "Validation or request error",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Account or transfer not found",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "409", description = "Business rule conflict (limits, disabled transfers, insufficient funds)",
                content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
})
@RequestMapping("/api/v1/transfers")
@RestController
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> createTransfer(
            @Valid @RequestBody TransferRequest request,
            @RequestHeader("Idempotency-Key") UUID idempotencyKey,
            @AuthenticationPrincipal UserDetails userDetails) {
        TransferService.TransferResult result = transferService.transfer(
                request.fromAccountId(), request.toAccountId(), request.amount(),
                userDetails.getUsername(), idempotencyKey);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status)
                .body(TransferMapper.toResponse(result.transfer()));
    }
    @GetMapping("/{id}")
    public ResponseEntity<TransferResponse> getTransfer(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Transfer transfer = transferService.getById(id, userDetails.getUsername());
        return ResponseEntity.ok(TransferMapper.toResponse(transfer));
    }

    @Operation(summary = "Get transfer history for an account")
    @GetMapping("/account/{accountId}")
    public Page<TransferResponse> getAccountTransfers(
            @PathVariable Long accountId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) BigDecimal minAmount,
            @AuthenticationPrincipal UserDetails userDetails) {
        return transferService
                .getHistory(accountId, status, minAmount, pageable, userDetails.getUsername())
                .map(TransferMapper::toResponse);
    }
}