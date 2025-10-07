package com.example.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.dto.AccountRequest;
import com.example.model.Account;
import com.example.model.Customer;
import com.example.repository.AccountRepository;
import com.example.repository.CustomerRepository;

@Service
public class AccountServiceImpl implements AccountService {

    private static final Logger logger = LoggerFactory.getLogger(AccountServiceImpl.class);

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountServiceImpl(AccountRepository accountRepository,
                              CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public String createAccount(AccountRequest request) {
        try {
            Optional<Customer> optionalCustomer = customerRepository.findById(request.getCustomerId());
            if (optionalCustomer.isEmpty()) {
                logger.warn("Customer not found with id={}", request.getCustomerId());
                return "Account creation failed: Customer ID " + request.getCustomerId() + " does not exist.";
            }

            Account existingAccount = accountRepository.findByAccountNumber(request.getAccountNumber());
            if (existingAccount != null) {
                logger.warn("Duplicate account number detected: {}", request.getAccountNumber());
                return "Account already exists with account number: " + request.getAccountNumber();
            }

            Customer customer = optionalCustomer.get();
            Account account = new Account();
            account.setAccountType(request.getAccountType());
            account.setBankName(request.getBankName());
            account.setBranch(request.getBranch());
            account.setBalance(request.getBalance());
            account.setStatus(request.getStatus());
            account.setAccountNumber(request.getAccountNumber());
            account.setIfscCode(request.getIfscCode());
            account.setNameOnAccount(request.getNameOnAccount());
            account.setPhoneLinkedWithBank(request.getPhoneLinkedWithBank());
            account.setSavingAmount(request.getSavingAmount());
            account.setCustomer(customer);

            logger.info("Creating account for customerId={} with accountNumber={}",
                    request.getCustomerId(), request.getAccountNumber());

            int rows = accountRepository.save(account);

            if (rows > 0) {
                logger.info("Account created successfully for holder: {}", account.getNameOnAccount());
                return "Account created successfully for holder: " + account.getNameOnAccount();
            } else {
                logger.error("Failed to create account for customerId={}", request.getCustomerId());
                return "Failed to create account.";
            }

        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            logger.error(" Data integrity violation while creating account: {}", e.getMessage(), e);
            return "Account creation failed: duplicate or invalid data.";
        } catch (Exception e) {
            logger.error(" Exception while creating account: {}", e.getMessage(), e);
            return "An unexpected error occurred while creating account.";
        }
    }

    @Override
    public Account getAccountById(Long id) {
        logger.info("Fetching account with id={}", id);
        Account account = accountRepository.findById(id);
        if (account == null) {
            throw new RuntimeException("Account not found with id " + id);
        }
        logger.info("Account fetched successfully: accountNumber={}", account.getAccountNumber());
        return account;
    }

    @Override
    public List<Account> getAllAccounts() {
        logger.info("Fetching all accounts");
        return accountRepository.findAll();
    }

    @Override
    public boolean updateBalance(Long accountId, double newBalance) {
        logger.info("Updating balance for accountId={} to newBalance={}", accountId, newBalance);
        Account account = accountRepository.findById(accountId);
        if (account == null) {
            throw new RuntimeException("Account not found with id " + accountId);
        }
        int rows = accountRepository.updateBalance(accountId, newBalance);
        if (rows == 0) {
            throw new RuntimeException("Failed to update balance for accountId " + accountId);
        }
        logger.info("Balance updated successfully for accountId={}", accountId);
        return true;
    }

    @Override
    public boolean deleteAccount(Long accountId) {
        logger.info("Deleting account with accountId={}", accountId);
        Account account = accountRepository.findById(accountId);
        if (account == null) {
            throw new RuntimeException("Account not found with id " + accountId);
        }
        int rows = accountRepository.deleteById(accountId);
        if (rows == 0) {
            throw new RuntimeException("Failed to delete account with id " + accountId);
        }
        logger.info("Account deleted successfully: accountId={}", accountId);
        return true;
    }
}
