package com.egx.nanobank.application.service;

import com.egx.nanobank.application.dto.CreateTransactionRequest;
import com.egx.nanobank.application.dto.TransactionDto;
import com.egx.nanobank.application.mapper.TransactionMapper;
import com.egx.nanobank.domain.entity.Transaction;
import com.egx.nanobank.domain.entity.TransactionType;
import com.egx.nanobank.domain.entity.Wallet;
import com.egx.nanobank.domain.repository.TransactionRepository;
import com.egx.nanobank.domain.repository.WalletRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final TransactionMapper transactionMapper;

    @Transactional(readOnly = true)
    public List<TransactionDto> getTransactionsByWallet(String walletId) {
        List<Transaction> transactions = transactionRepository.findByWalletId(walletId);
        return transactionMapper.toDtoList(transactions);
    }

    @Transactional
    public TransactionDto createTransaction(CreateTransactionRequest request) {
        Wallet wallet = walletRepository.findById(request.getWalletId())
                .orElseThrow(() -> new EntityNotFoundException("Billetera no encontrada"));

        Transaction transaction = Transaction.builder()
                .wallet(wallet)
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .description(request.getDescription())
                .date(request.getDate())
                .build();

        if (request.getType() == TransactionType.INCOME) {
            wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        } else {
            wallet.setBalance(wallet.getBalance().subtract(request.getAmount()));
        }

        walletRepository.save(wallet);
        return transactionMapper.toDto(transactionRepository.save(transaction));
    }

    @Transactional
    public void moveTransaction(String transactionId, String newWalletId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new EntityNotFoundException("Transacción no encontrada"));
        
        Wallet currentWallet = transaction.getWallet();
        if (currentWallet.getId().equals(newWalletId)) {
            return; // mismo origen y destino
        }

        Wallet newWallet = walletRepository.findById(newWalletId)
                .orElseThrow(() -> new EntityNotFoundException("Billetera destino no encontrada"));

        // Revertir en la billetera original
        if (transaction.getType() == TransactionType.INCOME) {
            currentWallet.setBalance(currentWallet.getBalance().subtract(transaction.getAmount()));
        } else {
            currentWallet.setBalance(currentWallet.getBalance().add(transaction.getAmount()));
        }

        // Aplicar en la nueva billetera
        if (transaction.getType() == TransactionType.INCOME) {
            newWallet.setBalance(newWallet.getBalance().add(transaction.getAmount()));
        } else {
            newWallet.setBalance(newWallet.getBalance().subtract(transaction.getAmount()));
        }

        transaction.setWallet(newWallet);

        walletRepository.save(currentWallet);
        walletRepository.save(newWallet);
        transactionRepository.save(transaction);
    }
}
