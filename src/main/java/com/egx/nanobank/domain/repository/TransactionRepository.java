package com.egx.nanobank.domain.repository;

import com.egx.nanobank.domain.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    List<Transaction> findByWalletId(String walletId);
    List<Transaction> findByWalletUserId(String userId);
}
