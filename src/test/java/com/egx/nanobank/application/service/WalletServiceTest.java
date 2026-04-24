package com.egx.nanobank.application.service;

import com.egx.nanobank.application.dto.CreateWalletRequest;
import com.egx.nanobank.application.dto.WalletDto;
import com.egx.nanobank.domain.entity.User;
import com.egx.nanobank.domain.entity.Wallet;
import com.egx.nanobank.domain.repository.UserRepository;
import com.egx.nanobank.domain.repository.WalletRepository;
import com.egx.nanobank.application.mapper.WalletMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionService transactionService;

    @Mock
    private WalletMapper walletMapper;

    @InjectMocks
    private WalletService walletService;

    private User mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setId("user123");
        mockUser.setEmail("test@nanobank.com");
    }

    @Test
    void createWallet_ShouldCreateSuccessfully_AndGenerateInitialTransaction_WhenBalanceIsGreaterThanZero() {
        // Arrange
        String userId = "user123";
        CreateWalletRequest request = new CreateWalletRequest();
        request.setName("Savings");
        request.setInitialBalance(new BigDecimal("100.00"));

        Wallet savedWallet = new Wallet();
        savedWallet.setId("wallet123");
        savedWallet.setName("Savings");
        savedWallet.setBalance(new BigDecimal("100.00"));
        savedWallet.setUser(mockUser);

        WalletDto expectedDto = new WalletDto();
        expectedDto.setId("wallet123");
        expectedDto.setName("Savings");
        expectedDto.setBalance(new BigDecimal("100.00"));

        when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(walletRepository.save(any(Wallet.class))).thenReturn(savedWallet);
        when(walletMapper.toDto(savedWallet)).thenReturn(expectedDto);

        // Act
        WalletDto result = walletService.createWallet(userId, request);

        // Assert
        assertNotNull(result);
        assertEquals("Savings", result.getName());
        assertEquals(new BigDecimal("100.00"), result.getBalance());

        // Verificar que se haya guardado en el repositorio
        verify(walletRepository, times(1)).save(any(Wallet.class));

        // IMPORTANT: Verify that a transaction was generated because the balance > 0
        verify(transactionService, times(1)).createInitialTransaction(
                eq(savedWallet),
                argThat(txRequest -> txRequest.getAmount().compareTo(new BigDecimal("100.00")) == 0)
        );
    }

    @Test
    void createWallet_ShouldCreateSuccessfully_AndNOTGenerateTransaction_WhenBalanceIsZero() {
        // Arrange
        String userId = "user123";
        CreateWalletRequest request = new CreateWalletRequest();
        request.setName("Empty Wallet");
        request.setInitialBalance(BigDecimal.ZERO);

        Wallet savedWallet = new Wallet();
        savedWallet.setId("wallet456");
        savedWallet.setName("Empty Wallet");
        savedWallet.setBalance(BigDecimal.ZERO);
        savedWallet.setUser(mockUser);

        WalletDto expectedDto = new WalletDto();
        expectedDto.setId("wallet456");
        expectedDto.setName("Empty Wallet");
        expectedDto.setBalance(BigDecimal.ZERO);

        when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(walletRepository.save(any(Wallet.class))).thenReturn(savedWallet);
        when(walletMapper.toDto(savedWallet)).thenReturn(expectedDto);

        // Act
        WalletDto result = walletService.createWallet(userId, request);

        // Assert
        assertNotNull(result);
        assertEquals(BigDecimal.ZERO, result.getBalance());

        // Verify save was called
        verify(walletRepository, times(1)).save(any(Wallet.class));

        // IMPORTANT: Verify that NO transaction was generated because balance == 0
        verify(transactionService, never()).createInitialTransaction(any(), any());
    }
}
