package com.example.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.example.model.ModeOfTransaction;
import com.example.model.Transaction;
import com.example.model.TransactionType;

@Repository
public class TransactionRepository {

    private final JdbcTemplate jdbcTemplate;

    public TransactionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

   
    public Transaction save(Transaction transaction) {
        String sql = "INSERT INTO transaction_details " +
                "(utr_number, date_of_transaction, transaction_amount, debited_date, " +
                "balance_amount, description, modified_by, receiver_by, transaction_type, mode_of_transaction, account_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, transaction.getUtrNumber());
            ps.setTimestamp(2, Timestamp.valueOf(transaction.getDateOfTransaction()));
            ps.setDouble(3, transaction.getTransactionAmount());
            ps.setTimestamp(4, transaction.getDebitedDate() != null ? Timestamp.valueOf(transaction.getDebitedDate()) : null);
            ps.setDouble(5, transaction.getBalanceAmount());
            ps.setString(6, transaction.getDescription());
            ps.setString(7, transaction.getModifiedBy());
            ps.setString(8, transaction.getReceiverBy());
            ps.setString(9, transaction.getTransactionType().name().toLowerCase()); // enum('deposit','withdrawal') in DB
            ps.setString(10, transaction.getModeOfTransaction().name()); // VARCHAR(20) OK
            ps.setLong(11, transaction.getAccountId());
            return ps;
        }, keyHolder);

        
        if (keyHolder.getKey() != null) {
            transaction.setTransactionId(keyHolder.getKey().longValue());
        }

        return transaction;
    }

  
    public List<Transaction> findByAccountId(Long accountId) {
        String sql = "SELECT * FROM transaction_details WHERE account_id = ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Transaction t = new Transaction();
            t.setTransactionId(rs.getLong("transaction_id"));
            t.setUtrNumber(rs.getString("utr_number"));
            t.setDateOfTransaction(rs.getTimestamp("date_of_transaction").toLocalDateTime());
            t.setTransactionAmount(rs.getDouble("transaction_amount"));
            t.setDebitedDate(rs.getTimestamp("debited_date") != null
                    ? rs.getTimestamp("debited_date").toLocalDateTime() : null);
            t.setBalanceAmount(rs.getDouble("balance_amount"));
            t.setDescription(rs.getString("description"));
            t.setModifiedBy(rs.getString("modified_by"));
            t.setReceiverBy(rs.getString("receiver_by"));
            t.setTransactionType(TransactionType.valueOf(rs.getString("transaction_type").toUpperCase())); // convert db lowercase -> enum uppercase
            t.setModeOfTransaction(ModeOfTransaction.valueOf(rs.getString("mode_of_transaction").toUpperCase()));
            t.setAccountId(rs.getLong("account_id"));
            return t;
        }, accountId);
    }
}
