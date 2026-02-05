package main.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.dto.params.TransactionFilterParams;
import main.dto.transaction.*;
import main.service.TransactionService;
import main.validation.ValidBody;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/transactions")
@RequiredArgsConstructor
@Validated
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionDecisionResponse create(
            @ValidBody TransactionRequest request,
            @AuthenticationPrincipal String currentUserId,
            Authentication authentication
    ) {
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        return transactionService.processTransaction(request, currentUserId, role);
    }

    @GetMapping
    public TransactionListResponse getAll(
            @Valid TransactionFilterParams params,
            @AuthenticationPrincipal String currentUserId,
            Authentication authentication
    ) {
        String role = authentication.getAuthorities().iterator().next().getAuthority();

        return transactionService.getAll(params, currentUserId, role);
    }

    @GetMapping("/{id}")
    public TransactionDecisionResponse getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal String currentUserId,
            Authentication authentication
    ) {
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        return transactionService.getById(id, currentUserId, role);
    }

    @PostMapping("/batch")
    public ResponseEntity<BatchTransactionResponse> createBatchTransactions(
            @ValidBody BatchTransactionRequest request,
            @AuthenticationPrincipal String currentUserId,
            Authentication authentication
    ) {
        String role = authentication.getAuthorities().iterator().next().getAuthority();
        BatchTransactionResponse response = transactionService.processBatch(request, currentUserId, role);

        boolean hasErrors = response.getItems().stream()
                .anyMatch(item -> item.getError() != null);

        HttpStatus status = hasErrors ? HttpStatus.MULTI_STATUS : HttpStatus.CREATED;

        return ResponseEntity.status(status).body(response);
    }
}
