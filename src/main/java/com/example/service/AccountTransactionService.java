package com.example.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.dto.AccountTransactionDTO;
import com.example.model.Account;
import com.example.model.Transaction;
import com.example.repository.AccountRepository;
import com.example.repository.TransactionRepository;

@Service
public class AccountTransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountTransactionService(AccountRepository accountRepository,
                                     TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public AccountTransactionDTO getAccountWithTransactions(Long accountId) {
       
        Account account = accountRepository.findById(accountId);

        if (account == null) {
            throw new RuntimeException("Account not found");
        }

        List<Transaction> transactions = transactionRepository.findByAccountId(accountId);

        return new AccountTransactionDTO(
                account.getAccountId(),
                account.getAccountType(),
                account.getBankName(),
                account.getBranch(),
                account.getBalance(),
                transactions
        );
    }
}

