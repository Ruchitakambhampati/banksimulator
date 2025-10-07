package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.model.Customer;
import com.example.repository.AccountRepository;
import com.example.repository.CustomerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;


@SpringBootTest
@AutoConfigureMockMvc
public class CustomerUniqueConstraintTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDb() {
        // Delete dependent tables first to avoid FK constraint issues
        jdbcTemplate.execute("DELETE FROM transaction_details");
        accountRepository.deleteAll();
        customerRepository.deleteAll();
    }

    private String asJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    private Customer buildValidCustomer() {
        Customer customer = new Customer();
        customer.setUsername("ruchi");
        customer.setPassword("secret123");
        customer.setAadharNumber("123456789012");
        customer.setEmail("test@gmail.com");
        customer.setPhoneNumber("9876543210");
        customer.setAge(22);
        return customer;
    }

   @Test
void testDuplicateEmail() throws Exception {
    customerRepository.save(buildValidCustomer());

    Customer duplicate = buildValidCustomer();
    duplicate.setAadharNumber("987654321012");
    duplicate.setPhoneNumber("9999999999");

    mockMvc.perform(post("/customers/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content(asJson(duplicate)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("Email already exists"));  // updated
}

@Test
void testDuplicatePhoneNumber() throws Exception {
    customerRepository.save(buildValidCustomer());

    Customer duplicate = buildValidCustomer();
    duplicate.setEmail("newmail@gmail.com");
    duplicate.setAadharNumber("987654321012");

    mockMvc.perform(post("/customers/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content(asJson(duplicate)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("Phone number already exists")); // updated
}

@Test
void testDuplicateAadhar() throws Exception {
    customerRepository.save(buildValidCustomer());

    Customer duplicate = buildValidCustomer();
    duplicate.setEmail("newmail@gmail.com");
    duplicate.setPhoneNumber("9999999999");

    mockMvc.perform(post("/customers/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content(asJson(duplicate)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("Aadhar number already exists")); // updated
}

}

