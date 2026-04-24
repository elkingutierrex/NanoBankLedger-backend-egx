package com.egx.nanobank.presentation.controller;

import com.egx.nanobank.application.dto.CreateTransactionRequest;
import com.egx.nanobank.application.dto.TransactionDto;
import com.egx.nanobank.application.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Para desarrollo
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping("/wallet/{walletId}")
    public ResponseEntity<List<TransactionDto>> getTransactionsByWallet(@PathVariable String walletId) {
        return ResponseEntity.ok(transactionService.getTransactionsByWallet(walletId));
    }

    @PostMapping
    public ResponseEntity<TransactionDto> createTransaction(@Valid @RequestBody CreateTransactionRequest request) {
        return new ResponseEntity<>(transactionService.createTransaction(request), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/move")
    public ResponseEntity<Void> moveTransaction(
            @PathVariable String id,
            @RequestParam String newWalletId) {
        
        transactionService.moveTransaction(id, newWalletId);
        return ResponseEntity.noContent().build();
    }
}
