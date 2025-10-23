package com.example.repository;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.example.model.Account;
import com.example.model.Customer;

@Repository
public class AccountRepository {

    private final JdbcTemplate jdbcTemplate;

    public AccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int save(Account account) {
        String sql = "INSERT INTO account_details " +
                "(customer_id, account_number, name_on_account, account_type, bank_name, branch, balance, status, ifsc_code, phone_linked_with_bank, saving_amount) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        return jdbcTemplate.update(sql,
                account.getCustomer().getCustomerId(),
                account.getAccountNumber(),
                account.getNameOnAccount(),
                account.getAccountType(),
                account.getBankName(),
                account.getBranch(),
                account.getBalance(),
                account.getStatus(),
                account.getIfscCode(),
                account.getPhoneLinkedWithBank(),
                account.getSavingAmount()
        );
    }

    public Account findById(Long accountId) {
        String sql = "SELECT a.*, c.customer_id, c.username, c.email, c.phone_number, c.pin " +
                     "FROM account_details a " +
                     "LEFT JOIN customer_details c ON a.customer_id = c.customer_id " +
                     "WHERE a.account_id = ?";

        List<Account> accounts = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Account a = new Account();
            a.setAccountId(rs.getLong("account_id"));
            a.setAccountNumber(rs.getString("account_number"));
            a.setNameOnAccount(rs.getString("name_on_account"));
            a.setAccountType(rs.getString("account_type"));
            a.setBankName(rs.getString("bank_name"));
            a.setBranch(rs.getString("branch"));
            a.setBalance(rs.getDouble("balance"));
            a.setStatus(rs.getString("status"));
            a.setIfscCode(rs.getString("ifsc_code"));
            a.setPhoneLinkedWithBank(rs.getString("phone_linked_with_bank"));
            a.setSavingAmount(rs.getDouble("saving_amount"));

            Customer c = new Customer();
            c.setCustomerId(rs.getInt("customer_id"));
            c.setUsername(rs.getString("username"));
            c.setEmail(rs.getString("email"));
            c.setPhoneNumber(rs.getString("phone_number"));
            c.setPin(rs.getString("pin")); 
            a.setCustomer(c);

            return a;
        }, accountId);

        return accounts.isEmpty() ? null : accounts.get(0);
    }

    public List<Account> findAll() {
        String sql = "SELECT a.*, c.customer_id, c.username, c.email, c.phone_number, c.pin " +
                     "FROM account_details a " +
                     "LEFT JOIN customer_details c ON a.customer_id = c.customer_id";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Account a = new Account();
            a.setAccountId(rs.getLong("account_id"));
            a.setAccountNumber(rs.getString("account_number"));
            a.setNameOnAccount(rs.getString("name_on_account"));
            a.setAccountType(rs.getString("account_type"));
            a.setBankName(rs.getString("bank_name"));
            a.setBranch(rs.getString("branch"));
            a.setBalance(rs.getDouble("balance"));
            a.setStatus(rs.getString("status"));
            a.setIfscCode(rs.getString("ifsc_code"));
            a.setPhoneLinkedWithBank(rs.getString("phone_linked_with_bank"));
            a.setSavingAmount(rs.getDouble("saving_amount"));

            Customer c = new Customer();
            c.setCustomerId(rs.getInt("customer_id"));
            c.setUsername(rs.getString("username"));
            c.setEmail(rs.getString("email"));
            c.setPhoneNumber(rs.getString("phone_number"));
            c.setPin(rs.getString("pin")); 
            a.setCustomer(c);

            return a;
        });
    }

    public Account findByAccountNumber(String accountNumber) {
        String sql = "SELECT a.*, c.customer_id, c.username, c.email, c.phone_number, c.pin " +
                     "FROM account_details a " +
                     "LEFT JOIN customer_details c ON a.customer_id = c.customer_id " +
                     "WHERE a.account_number = ?";

        List<Account> accounts = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Account a = new Account();
            a.setAccountId(rs.getLong("account_id"));
            a.setAccountNumber(rs.getString("account_number"));
            a.setNameOnAccount(rs.getString("name_on_account"));
            a.setAccountType(rs.getString("account_type"));
            a.setBankName(rs.getString("bank_name"));
            a.setBranch(rs.getString("branch"));
            a.setBalance(rs.getDouble("balance"));
            a.setStatus(rs.getString("status"));
            a.setIfscCode(rs.getString("ifsc_code"));
            a.setPhoneLinkedWithBank(rs.getString("phone_linked_with_bank"));
            a.setSavingAmount(rs.getDouble("saving_amount"));

            Customer c = new Customer();
            c.setCustomerId(rs.getInt("customer_id"));
            c.setUsername(rs.getString("username"));
            c.setEmail(rs.getString("email"));
            c.setPhoneNumber(rs.getString("phone_number"));
            c.setPin(rs.getString("pin")); // ✅ Added PIN
            a.setCustomer(c);

            return a;
        }, accountNumber);

        return accounts.isEmpty() ? null : accounts.get(0);
    }

    public int updateBalance(Long accountId, double newBalance) {
        String sql = "UPDATE account_details SET balance = ? WHERE account_id = ?";
        return jdbcTemplate.update(sql, newBalance, accountId);
    }

    public int deleteById(Long accountId) {
        String sql = "DELETE FROM account_details WHERE account_id = ?";
        return jdbcTemplate.update(sql, accountId);
    }

    public int deleteAll() {
        String sql = "DELETE FROM account_details";
        return jdbcTemplate.update(sql);
    }
}
