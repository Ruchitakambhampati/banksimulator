package com.example.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.model.Customer;
import com.example.repository.CustomerRepository;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public Customer createCustomer(Customer customer) {
       
        if (customer.getPin() == null || !customer.getPin().matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must be a valid 4-digit number");
        }

       
        if (customerRepository.findByEmail(customer.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

       
        if (customerRepository.findByPhoneNumber(customer.getPhoneNumber()).isPresent()) {
            throw new IllegalArgumentException("Phone number already exists");
        }

        
        if (customerRepository.findByAadharNumber(customer.getAadharNumber()).isPresent()) {
            throw new IllegalArgumentException("Aadhar number already exists");
        }

        return customerRepository.save(customer);
    }

    @Override
    @Transactional
    public Customer updateCustomer(Integer id, Customer customer) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id " + id));

        
        if (customer.getPin() != null && !customer.getPin().matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must be a valid 4-digit number");
        }

        existing.setUsername(customer.getUsername());
        existing.setPhoneNumber(customer.getPhoneNumber());
        existing.setEmail(customer.getEmail());
        existing.setPermanentAddress(customer.getPermanentAddress());
        existing.setState(customer.getState());
        existing.setCity(customer.getCity());
        existing.setCountry(customer.getCountry());
        existing.setDob(customer.getDob());
        existing.setGender(customer.getGender());
        existing.setFatherName(customer.getFatherName());
        existing.setMotherName(customer.getMotherName());
        existing.setStatus(customer.getStatus());
        existing.setAge(customer.getAge());

        
        if (customer.getPin() != null) {
            existing.setPin(customer.getPin());
        }

        return customerRepository.save(existing);
    }

    @Override
    public void deleteCustomer(Integer id) {
        customerRepository.deleteById(id);
    }

    @Override
    public Customer getCustomerById(Integer id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id " + id));
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
}

