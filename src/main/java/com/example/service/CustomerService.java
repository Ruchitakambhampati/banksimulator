package com.example.service;

import java.util.List;

import com.example.model.Customer;

public interface CustomerService {
    Customer createCustomer(Customer customer);
    Customer updateCustomer(Integer id, Customer customer);
    void deleteCustomer(Integer id);
    Customer getCustomerById(Integer id);
    List<Customer> getAllCustomers();
}
