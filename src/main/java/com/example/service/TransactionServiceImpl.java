package com.example.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.exception.InsufficientBalanceException;
import com.example.exception.ReceiverNotFoundException;
import com.example.exception.SenderNotFoundException;
import com.example.model.Account;
import com.example.model.ModeOfTransaction;
import com.example.model.Transaction;
import com.example.model.TransactionType;
import com.example.repository.AccountRepository;
import com.example.repository.TransactionRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

    private static final Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final NotificationService notificationService;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  AccountRepository accountRepository,
                                  NotificationService notificationService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.notificationService = notificationService;
    }

   
    @Override
    @Transactional
    public Transaction transfer(String senderAccNum, String receiverAccNum, Double amount, String pin) {
        try {
            logger.info("Initiating secure transfer of ₹{} from {} to {}", amount, senderAccNum, receiverAccNum);

            Account sender = accountRepository.findByAccountNumber(senderAccNum);
            if (sender == null) {
                throw new SenderNotFoundException("Sender account not found: " + senderAccNum);
            }

            
            String storedPin = sender.getCustomer().getPin();
            if (storedPin == null || !storedPin.equals(pin)) {
                logger.warn("Invalid PIN for sender account: {}", senderAccNum);
                throw new IllegalArgumentException("Invalid transaction PIN. Please enter the correct 4-digit PIN.");
            }

            if (sender.getBalance() < amount) {
                throw new InsufficientBalanceException("Insufficient balance in sender account");
            }

            Account receiver = accountRepository.findByAccountNumber(receiverAccNum);
            if (receiver == null) {
                throw new ReceiverNotFoundException("Receiver account not found: " + receiverAccNum);
            }

            double senderNewBalance = sender.getBalance() - amount;
            double receiverNewBalance = receiver.getBalance() + amount;
            accountRepository.updateBalance(sender.getAccountId(), senderNewBalance);
            accountRepository.updateBalance(receiver.getAccountId(), receiverNewBalance);

            logger.info("Balances updated. Sender: {}, Receiver: {}", senderNewBalance, receiverNewBalance);

            String utr = "UTR" + System.currentTimeMillis();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

          
            Transaction senderTxn = new Transaction();
            senderTxn.setAccountId(sender.getAccountId());
            senderTxn.setTransactionAmount(amount);
            senderTxn.setTransactionType(TransactionType.WITHDRAWAL);
            senderTxn.setModeOfTransaction(ModeOfTransaction.ONLINE);
            senderTxn.setReceiverBy("Transferred to " + receiverAccNum);
            senderTxn.setDateOfTransaction(LocalDateTime.now());
            senderTxn.setBalanceAmount(senderNewBalance);
            senderTxn.setUtrNumber(utr + "01");
            transactionRepository.save(senderTxn);

           
            try {
                String debitMessage = String.format(
                        "Dear %s,\n\nAn amount of ₹%.2f has been debited from your account ending with %s on %s.\n\nTransaction Reference: %s\nAvailable Balance: ₹%.2f\n\nThank you for banking with us,\nBank Simulator Team",
                        sender.getCustomer().getUsername(),
                        amount,
                        senderAccNum.substring(senderAccNum.length() - 4),
                        timestamp,
                        utr,
                        senderNewBalance
                );
                notificationService.sendNotification(
                        sender.getCustomer().getEmail(),
                        "Debit Alert - ₹" + amount + " debited",
                        debitMessage
                );
            } catch (Exception e) {
                logger.error("Failed to send debit email: {}", e.getMessage());
            }

            
            Transaction receiverTxn = new Transaction();
            receiverTxn.setAccountId(receiver.getAccountId());
            receiverTxn.setTransactionAmount(amount);
            receiverTxn.setTransactionType(TransactionType.DEPOSIT);
            receiverTxn.setModeOfTransaction(ModeOfTransaction.ONLINE);
            receiverTxn.setReceiverBy("Received from " + senderAccNum);
            receiverTxn.setDateOfTransaction(LocalDateTime.now());
            receiverTxn.setBalanceAmount(receiverNewBalance);
            receiverTxn.setUtrNumber(utr + "02");
            transactionRepository.save(receiverTxn);

            
            try {
                String creditMessage = String.format(
                        "Dear %s,\n\nAn amount of ₹%.2f has been credited to your account ending with %s on %s.\n\nTransaction Reference: %s\nAvailable Balance: ₹%.2f\n\nThank you for banking with us,\nBank Simulator Team",
                        receiver.getCustomer().getUsername(),
                        amount,
                        receiverAccNum.substring(receiverAccNum.length() - 4),
                        timestamp,
                        utr,
                        receiverNewBalance
                );
                notificationService.sendNotification(
                        receiver.getCustomer().getEmail(),
                        "Credit Alert - ₹" + amount + " credited",
                        creditMessage
                );
            } catch (Exception e) {
                logger.error("Failed to send credit email: {}", e.getMessage());
            }

            return senderTxn;

        } catch (Exception e) {
            logger.error("Exception during transfer: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<Transaction> getTransactionsByAccountNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new SenderNotFoundException("Account not found with number " + accountNumber);
        }
        return transactionRepository.findByAccountId(account.getAccountId());
    }

    @Override
    public ByteArrayInputStream exportTransactionsToExcel(String accountNumber) {
        try {
            Account account = accountRepository.findByAccountNumber(accountNumber);
            if (account == null) {
                throw new SenderNotFoundException("Account not found with number " + accountNumber);
            }

            List<Transaction> transactions = transactionRepository.findByAccountId(account.getAccountId());
            if (transactions.isEmpty()) {
                throw new IllegalArgumentException("No transactions found for account number: " + accountNumber);
            }

            try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                Sheet sheet = workbook.createSheet("Transactions");
                String[] headers = {"Transaction ID", "Type", "Mode", "Receiver/Sender", "Amount", "Date", "Balance", "UTR"};
                Row headerRow = sheet.createRow(0);
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                }

                int rowIdx = 1;
                for (Transaction tx : transactions) {
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(tx.getTransactionId());
                    row.createCell(1).setCellValue(tx.getTransactionType().toString());
                    row.createCell(2).setCellValue(tx.getModeOfTransaction().toString());
                    row.createCell(3).setCellValue(tx.getReceiverBy());
                    row.createCell(4).setCellValue(tx.getTransactionAmount());
                    row.createCell(5).setCellValue(tx.getDateOfTransaction().toString());
                    row.createCell(6).setCellValue(tx.getBalanceAmount());
                    row.createCell(7).setCellValue(tx.getUtrNumber());
                }

                for (int i = 0; i < headers.length; i++) {
                    sheet.autoSizeColumn(i);
                }

                workbook.write(out);
                return new ByteArrayInputStream(out.toByteArray());
            }
        } catch (Exception e) {
            logger.error("Error exporting transactions: {}", e.getMessage());
            throw new RuntimeException("Failed to export transactions: " + e.getMessage());
        }
    }
}








// package com.example.service;

// import java.io.ByteArrayInputStream;
// import java.io.ByteArrayOutputStream;
// import java.time.LocalDateTime;
// import java.time.format.DateTimeFormatter;
// import java.util.List;

// import org.apache.poi.ss.usermodel.Cell;
// import org.apache.poi.ss.usermodel.Row;
// import org.apache.poi.ss.usermodel.Sheet;
// import org.apache.poi.ss.usermodel.Workbook;
// import org.apache.poi.xssf.usermodel.XSSFWorkbook;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import com.example.exception.InsufficientBalanceException;
// import com.example.exception.ReceiverNotFoundException;
// import com.example.exception.SenderNotFoundException;
// import com.example.model.Account;
// import com.example.model.ModeOfTransaction;
// import com.example.model.Transaction;
// import com.example.model.TransactionType;
// import com.example.repository.AccountRepository;
// import com.example.repository.TransactionRepository;

// @Service
// public class TransactionServiceImpl implements TransactionService {

//     private static final Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);

//     private final TransactionRepository transactionRepository;
//     private final AccountRepository accountRepository;
//     private final NotificationService notificationService;

//     public TransactionServiceImpl(TransactionRepository transactionRepository,
//                                   AccountRepository accountRepository,
//                                   NotificationService notificationService) {
//         this.transactionRepository = transactionRepository;
//         this.accountRepository = accountRepository;
//         this.notificationService = notificationService;
//     }

//     @Override
//     @Transactional
//     public Transaction transfer(String senderAccNum, String receiverAccNum, Double amount) {
//         try {
//             logger.info("Initiating transfer of ₹{} from {} to {}", amount, senderAccNum, receiverAccNum);

//             Account sender = accountRepository.findByAccountNumber(senderAccNum);
//             if (sender == null) {
//                 logger.warn("Sender account not found: {}", senderAccNum);
//                 throw new SenderNotFoundException("Sender account not found: " + senderAccNum);
//             }
//             if (sender.getBalance() < amount) {
//                 logger.warn("Insufficient balance in sender account: {}", senderAccNum);
//                 throw new InsufficientBalanceException("Insufficient balance in sender account");
//             }

           
//             Account receiver = accountRepository.findByAccountNumber(receiverAccNum);
//             if (receiver == null) {
//                 logger.warn("Receiver account not found: {}", receiverAccNum);
//                 throw new ReceiverNotFoundException("Receiver account not found: " + receiverAccNum);
//             }

         
//             double senderNewBalance = sender.getBalance() - amount;
//             double receiverNewBalance = receiver.getBalance() + amount;
//             accountRepository.updateBalance(sender.getAccountId(), senderNewBalance);
//             accountRepository.updateBalance(receiver.getAccountId(), receiverNewBalance);

//             logger.info("Balances updated. Sender: {}, Receiver: {}", senderNewBalance, receiverNewBalance);

//             String utr = "UTR" + System.currentTimeMillis();

            
//             Transaction senderTxn = new Transaction();
//             senderTxn.setAccountId(sender.getAccountId());
//             senderTxn.setTransactionAmount(amount);
//             senderTxn.setTransactionType(TransactionType.WITHDRAWAL);
//             senderTxn.setModeOfTransaction(ModeOfTransaction.ONLINE);
//             senderTxn.setReceiverBy("Transferred to " + receiverAccNum);
//             senderTxn.setDateOfTransaction(LocalDateTime.now());
//             senderTxn.setBalanceAmount(senderNewBalance);
//             senderTxn.setUtrNumber(utr + "01");
//             transactionRepository.save(senderTxn);

//             logger.info("Sender transaction recorded: {}", senderTxn.getUtrNumber());

          
//           String timestamp = LocalDateTime.now()
//         .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

// try {
//     String debitMessage = String.format(
//             "Dear %s,\n\n" +
//             "An amount of ₹%.2f has been debited from your account ending with %s on %s.\n\n" +
//             "Transaction Reference: %s\n" +
//             "Available Balance: ₹%.2f\n\n" +
//             "Thank you for banking with us,\n" +
//             "Bank Simulator Team",
//             sender.getCustomer().getUsername(),
//             amount,
//             senderAccNum.substring(senderAccNum.length() - 4),
//             timestamp,
//             utr,
//             sender.getBalance() - amount
//     );

//     notificationService.sendNotification(
//             sender.getCustomer().getEmail(),
//             "Debit Alert - ₹" + amount + " debited",
//             debitMessage
//     );
//     logger.info("Debit email sent to {}", sender.getCustomer().getEmail());
// } catch (Exception e) {
//     logger.error("Failed to send debit email: {}", e.getMessage(), e);
// }

            
//             Transaction receiverTxn = new Transaction();
//             receiverTxn.setAccountId(receiver.getAccountId());
//             receiverTxn.setTransactionAmount(amount);
//             receiverTxn.setTransactionType(TransactionType.DEPOSIT);
//             receiverTxn.setModeOfTransaction(ModeOfTransaction.ONLINE);
//             receiverTxn.setReceiverBy("Received from " + senderAccNum);
//             receiverTxn.setDateOfTransaction(LocalDateTime.now());
//             receiverTxn.setBalanceAmount(receiverNewBalance);
//             receiverTxn.setUtrNumber(utr + "02");
//             transactionRepository.save(receiverTxn);

//             logger.info("Receiver transaction recorded: {}", receiverTxn.getUtrNumber());

           
//            try {
//     String creditMessage = String.format(
//             "Dear %s,\n\n" +
//             "An amount of ₹%.2f has been credited to your account ending with %s on %s.\n\n" +
//             "Transaction Reference: %s\n" +
//             "Available Balance: ₹%.2f\n\n" +
//             "Thank you for banking with us,\n" +
//             "Bank Simulator Team",
//             receiver.getCustomer().getUsername(),
//             amount,
//             receiverAccNum.substring(receiverAccNum.length() - 4),
//             timestamp,
//             utr,
//             receiverNewBalance   
//     );

//     notificationService.sendNotification(
//             receiver.getCustomer().getEmail(),
//             "Credit Alert - ₹" + amount + " credited",
//             creditMessage
//     );
//     logger.info("Credit email sent to {}", receiver.getCustomer().getEmail());
// } catch (Exception e) {
//     logger.error("Failed to send credit email: {}", e.getMessage(), e);
// }

//             return senderTxn;

//         } catch (Exception e) {
//             logger.error("Exception during transfer: {}", e.getMessage(), e);
//             throw e;
//         }
//     }

//     @Override
//     public List<Transaction> getTransactionsByAccountNumber(String accountNumber) {
//         try {
//             logger.info("Fetching transactions for account number: {}", accountNumber);
//             Account account = accountRepository.findByAccountNumber(accountNumber);
//             if (account == null) {
//                 logger.warn("Account not found: {}", accountNumber);
//                 throw new SenderNotFoundException("Account not found with number " + accountNumber);
//             }
//             return transactionRepository.findByAccountId(account.getAccountId());
//         } catch (Exception e) {
//             logger.error("Exception while fetching transactions for {}: {}", accountNumber, e.getMessage(), e);
//             throw e;
//         }
//     }
//     @Override
// public ByteArrayInputStream exportTransactionsToExcel(String accountNumber) {
//     try {
//         Account account = accountRepository.findByAccountNumber(accountNumber);
//         if (account == null) {
//             throw new SenderNotFoundException("Account not found with number " + accountNumber);
//         }

//         List<Transaction> transactions = transactionRepository.findByAccountId(account.getAccountId());
//         if (transactions.isEmpty()) {
//             throw new IllegalArgumentException("No transactions found for account number: " + accountNumber);
//         }

//         try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
//             Sheet sheet = workbook.createSheet("Transactions");

       
//             String[] headers = {"Transaction ID", "Type", "Mode", "Receiver / Sender", "Amount", "Date", "Balance", "UTR"};
//             Row headerRow = sheet.createRow(0);
//             for (int i = 0; i < headers.length; i++) {
//                 Cell cell = headerRow.createCell(i);
//                 cell.setCellValue(headers[i]);
//             }

          
//             int rowIdx = 1;
//             for (Transaction tx : transactions) {
//                 Row row = sheet.createRow(rowIdx++);
//                 row.createCell(0).setCellValue(tx.getTransactionId());
//                 row.createCell(1).setCellValue(tx.getTransactionType().toString());
//                 row.createCell(2).setCellValue(tx.getModeOfTransaction().toString());
//                 row.createCell(3).setCellValue(tx.getReceiverBy());
//                 row.createCell(4).setCellValue(tx.getTransactionAmount());
//                 row.createCell(5).setCellValue(tx.getDateOfTransaction().toString());
//                 row.createCell(6).setCellValue(tx.getBalanceAmount());
//                 row.createCell(7).setCellValue(tx.getUtrNumber());
//             }

         
//             for (int i = 0; i < headers.length; i++) {
//                 sheet.autoSizeColumn(i);
//             }

//             workbook.write(out);
//             return new ByteArrayInputStream(out.toByteArray());
//         }
//     } catch (Exception e) {
//         logger.error("Error exporting transactions for {}: {}", accountNumber, e.getMessage(), e);
//         throw new RuntimeException("Failed to export transactions: " + e.getMessage());
//     }
// }

// }



