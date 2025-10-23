package com.example.controller;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.exception.InsufficientBalanceException;
import com.example.exception.ReceiverNotFoundException;
import com.example.exception.SenderNotFoundException;
import com.example.model.ModeOfTransaction;
import com.example.model.Transaction;
import com.example.model.TransactionType;
import com.example.service.TransactionService;

@WebMvcTest(TransactionController.class)
public class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Test
    public void testTransferSuccess() throws Exception {
        Transaction mockTxn = new Transaction();
        mockTxn.setTransactionId(1L);
        mockTxn.setTransactionType(TransactionType.WITHDRAWAL);
        mockTxn.setModeOfTransaction(ModeOfTransaction.ONLINE);
        mockTxn.setTransactionAmount(500.0);
        mockTxn.setReceiverBy("Transferred to 20202020");

        Mockito.when(transactionService.transfer("10101010", "20202020", 500.0, "1234"))
                .thenReturn(mockTxn);

        String json = "{ \"senderAccountNumber\": \"10101010\", " +
                      "\"receiverAccountNumber\": \"20202020\", " +
                      "\"amount\": 500, " +
                      "\"pin\": \"1234\" }";

        mockMvc.perform(post("/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionType").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.transactionAmount").value(500.0))
                .andExpect(jsonPath("$.receiverBy").value("Transferred to 20202020"));
    }

    @Test
    public void testTransferFailure_InsufficientBalance() throws Exception {
        Mockito.when(transactionService.transfer("10101010", "20202020", 10000.0, "1234"))
                .thenThrow(new InsufficientBalanceException("Insufficient balance in sender account"));

        String json = "{ \"senderAccountNumber\": \"10101010\", " +
                      "\"receiverAccountNumber\": \"20202020\", " +
                      "\"amount\": 10000, " +
                      "\"pin\": \"1234\" }";

        mockMvc.perform(post("/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient balance in sender account"));
    }

    @Test
    public void testTransferFailure_SenderNotFound() throws Exception {
        Mockito.when(transactionService.transfer("00000000", "20202020", 500.0, "1234"))
                .thenThrow(new SenderNotFoundException("Sender account not found: 00000000"));

        String json = "{ \"senderAccountNumber\": \"00000000\", " +
                      "\"receiverAccountNumber\": \"20202020\", " +
                      "\"amount\": 500, " +
                      "\"pin\": \"1234\" }";

        mockMvc.perform(post("/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Sender account not found: 00000000"));
    }

    @Test
    public void testTransferFailure_ReceiverNotFound() throws Exception {
        Mockito.when(transactionService.transfer("10101010", "99999999", 500.0, "1234"))
                .thenThrow(new ReceiverNotFoundException("Receiver account not found: 99999999"));

        String json = "{ \"senderAccountNumber\": \"10101010\", " +
                      "\"receiverAccountNumber\": \"99999999\", " +
                      "\"amount\": 500, " +
                      "\"pin\": \"1234\" }";

        mockMvc.perform(post("/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Receiver account not found: 99999999"));
    }
}
