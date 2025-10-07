
package com.example.service;

import java.util.List;

import com.example.dto.AccountRequest;
import com.example.model.Account;

public interface AccountService {
    String createAccount(AccountRequest request);
    Account getAccountById(Long id);
    List<Account> getAllAccounts();
    boolean updateBalance(Long accountId, double newBalance);
    boolean deleteAccount(Long accountId);
}
