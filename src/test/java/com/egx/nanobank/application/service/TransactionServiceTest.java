package com.egx.nanobank.application.service;

import com.egx.nanobank.application.dto.CreateTransactionRequest;
import com.egx.nanobank.application.dto.TransactionDto;
import com.egx.nanobank.domain.entity.Transaction;
import com.egx.nanobank.domain.entity.Wallet;
import com.egx.nanobank.domain.repository.TransactionRepository;
import com.egx.nanobank.domain.repository.WalletRepository;
import com.egx.nanobank.application.mapper.TransactionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionMapper transactionMapper;

    @InjectMocks
    private TransactionService transactionService;

    private Wallet mockWallet;

    @BeforeEach
    void setUp() {
        mockWallet = new Wallet();
        mockWallet.setId("wallet-test-id");
        mockWallet.setName("Main Wallet");
        mockWallet.setBalance(new BigDecimal("500.00"));
    }

    @Test
    void createTransaction_ShouldDeductBalance_WhenTypeIsExpense_AndBalanceIsSufficient() {
        // Arrange
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setWalletId("wallet-test-id");
        request.setType("EXPENSE");
        request.setAmount(new BigDecimal("100.00"));
        request.setCategory("Food");
        request.setDescription("Lunch");

        Transaction savedTx = new Transaction();
        savedTx.setId("tx-123");
        savedTx.setType("EXPENSE");
        savedTx.setAmount(new BigDecimal("100.00"));
        savedTx.setWallet(mockWallet);

        TransactionDto expectedDto = new TransactionDto();
        expectedDto.setId("tx-123");
        expectedDto.setAmount(new BigDecimal("100.00"));

        when(walletRepository.findById("wallet-test-id")).thenReturn(Optional.of(mockWallet));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTx);
        when(transactionMapper.toDto(savedTx)).thenReturn(expectedDto);

        // Act
        TransactionDto result = transactionService.createTransaction(request);

        // Assert
        assertEquals(new BigDecimal("100.00"), result.getAmount());
        assertEquals(new BigDecimal("400.00"), mockWallet.getBalance()); // 500 - 100
        verify(walletRepository, times(1)).save(mockWallet);
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void createTransaction_ShouldThrowException_WhenTypeIsExpense_AndBalanceIsInsufficient() {
        // Arrange
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setWalletId("wallet-test-id");
        request.setType("EXPENSE");
        request.setAmount(new BigDecimal("600.00")); // More than 500

        when(walletRepository.findById("wallet-test-id")).thenReturn(Optional.of(mockWallet));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            transactionService.createTransaction(request);
        });

        assertEquals("Saldo insuficiente para realizar el flujo de gasto.", exception.getMessage());
        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void createTransaction_ShouldAddBalance_WhenTypeIsIncome() {
        // Arrange
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setWalletId("wallet-test-id");
        request.setType("INCOME");
        request.setAmount(new BigDecimal("200.00"));

        Transaction savedTx = new Transaction();
        when(walletRepository.findById("wallet-test-id")).thenReturn(Optional.of(mockWallet));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTx);
        when(transactionMapper.toDto(savedTx)).thenReturn(new TransactionDto());

        // Act
        transactionService.createTransaction(request);

        // Assert
        assertEquals(new BigDecimal("700.00"), mockWallet.getBalance()); // 500 + 200
        verify(walletRepository, times(1)).save(mockWallet);
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }
}
