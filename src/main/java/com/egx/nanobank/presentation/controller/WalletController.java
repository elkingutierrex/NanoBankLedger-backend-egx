package com.egx.nanobank.presentation.controller;

import com.egx.nanobank.application.dto.CreateWalletRequest;
import com.egx.nanobank.application.dto.WalletDto;
import com.egx.nanobank.application.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Para desarrollo
public class WalletController {

    private final WalletService walletService;

    @GetMapping
    public ResponseEntity<List<WalletDto>> getWallets(@RequestHeader(value = "X-User-Id", defaultValue = "user-dev-id") String userId) {
        return ResponseEntity.ok(walletService.getWalletsByUser(userId));
    }

    @PostMapping
    public ResponseEntity<WalletDto> createWallet(
            @RequestHeader(value = "X-User-Id", defaultValue = "user-dev-id") String userId,
            @Valid @RequestBody CreateWalletRequest request) {
        
        return new ResponseEntity<>(walletService.createWallet(userId, request), HttpStatus.CREATED);
    }
}
