package com.example.controller;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.dto.AccountRequest;
import com.example.model.Account;
import com.example.model.Customer;
import com.example.service.AccountService;

@WebMvcTest(AccountController.class)
public class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    private Account account;
    private AccountRequest request;

    @BeforeEach
    void setup() {
        Customer customer = new Customer();
        customer.setCustomerId(1);

        account = new Account();
        account.setAccountId(1L);
        account.setCustomer(customer);
        account.setAccountType("Savings");
        account.setBankName("HDFC");
        account.setBranch("Vizag");
        account.setBalance(1000.0);
        account.setStatus("Active");
        account.setAccountNumber("1234567890");
        account.setIfscCode("HDFC0001234");
        account.setNameOnAccount("Ruchita");
        account.setPhoneLinkedWithBank("9999999999");
        account.setSavingAmount(500.0);

        request = new AccountRequest();
        request.setCustomerId(1);
        request.setAccountType("Savings");
        request.setBankName("HDFC");
        request.setBranch("Vizag");
        request.setBalance(1000.0);
        request.setStatus("Active");
        request.setAccountNumber("1234567890");
        request.setIfscCode("HDFC0001234");
        request.setNameOnAccount("Ruchita");
        request.setPhoneLinkedWithBank("9999999999");
        request.setSavingAmount(500.0);
    }

   
    @Test
    void testCreateAccount_Success() throws Exception {
        Mockito.when(accountService.createAccount(any(AccountRequest.class)))
                .thenReturn("Account created successfully");

        mockMvc.perform(post("/accounts/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 1,
                                  "accountType": "Savings",
                                  "bankName": "HDFC",
                                  "branch": "Vizag",
                                  "balance": 1000.0,
                                  "status": "Active",
                                  "accountNumber": "1234567890",
                                  "ifscCode": "HDFC0001234",
                                  "nameOnAccount": "Ruchita",
                                  "phoneLinkedWithBank": "9999999999",
                                  "savingAmount": 500.0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Account created successfully"));
    }


    @Test
    void testGetAccountById_Success() throws Exception {
        Mockito.when(accountService.getAccountById(1L)).thenReturn(account);

        mockMvc.perform(get("/accounts/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(1))
                .andExpect(jsonPath("$.bankName").value("HDFC"));
    }

 
    @Test
    void testGetAccountById_NotFound() throws Exception {
        Mockito.when(accountService.getAccountById(999L)).thenReturn(null);

        mockMvc.perform(get("/accounts/get/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account not found with id 999"));
    }

   
    @Test
    void testGetAllAccounts() throws Exception {
        List<Account> list = Arrays.asList(account);
        Mockito.when(accountService.getAllAccounts()).thenReturn(list);

        mockMvc.perform(get("/accounts/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bankName").value("HDFC"));
    }

   
    @Test
    void testUpdateBalance_Success() throws Exception {
        Mockito.when(accountService.updateBalance(eq(1L), eq(2000.0))).thenReturn(true);

        mockMvc.perform(put("/accounts/update/1/balance")
                        .param("newBalance", "2000.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Balance updated successfully"));
    }

    @Test
    void testUpdateBalance_Failure_InvalidId() throws Exception {
        Mockito.when(accountService.updateBalance(eq(999L), eq(2000.0))).thenReturn(false);

        mockMvc.perform(put("/accounts/update/999/balance")
                        .param("newBalance", "2000.0"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account not found with id 999"));
    }

   
    @Test
    void testDeleteAccount_Success() throws Exception {
        Mockito.when(accountService.deleteAccount(1L)).thenReturn(true);

        mockMvc.perform(delete("/accounts/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Account deleted successfully"));
    }

    
    @Test
    void testDeleteAccount_NotFound() throws Exception {
        Mockito.when(accountService.deleteAccount(999L)).thenReturn(false);

        mockMvc.perform(delete("/accounts/delete/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Account not found with id 999"));
    }
}

