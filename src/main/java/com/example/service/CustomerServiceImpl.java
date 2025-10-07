package com.example.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.model.Customer;
import com.example.repository.CustomerRepository;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    @Override
    public Customer updateCustomer(Integer id, Customer customer) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id " + id));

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
