package com.egx.nanobank.application.service;

import com.egx.nanobank.application.dto.CreateWalletRequest;
import com.egx.nanobank.application.dto.WalletDto;
import com.egx.nanobank.application.mapper.WalletMapper;
import com.egx.nanobank.domain.entity.User;
import com.egx.nanobank.domain.entity.Wallet;
import com.egx.nanobank.domain.repository.UserRepository;
import com.egx.nanobank.domain.repository.WalletRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WalletService {
    
    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final WalletMapper walletMapper;

    @Transactional(readOnly = true)
    public List<WalletDto> getWalletsByUser(String userId) {
        List<Wallet> wallets = walletRepository.findByUserId(userId);
        return walletMapper.toDtoList(wallets);
    }

    @Transactional
    public WalletDto createWallet(String userId, CreateWalletRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Wallet newWallet = Wallet.builder()
                .name(request.getName())
                .currency(request.getCurrency())
                .balance(request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO)
                .user(user)
                .build();

        return walletMapper.toDto(walletRepository.save(newWallet));
    }
}
