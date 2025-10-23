package com.example.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.CustomerDTO;
import com.example.model.Customer;
import com.example.service.CustomerService;

@CrossOrigin(origins = "http://localhost:3000") 
@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    private CustomerDTO convertToDTO(Customer customer) {
        if (customer == null) return null;
        CustomerDTO dto = new CustomerDTO();
        dto.setCustomerId(customer.getCustomerId());
        dto.setUsername(customer.getUsername());
        dto.setEmail(customer.getEmail());
        dto.setPhoneNumber(customer.getPhoneNumber());
        dto.setPin(customer.getPin()); 
        return dto;
    }

   
    @PostMapping("/create")
    public ResponseEntity<CustomerDTO> create(@RequestBody Customer customer) {
        Customer saved = customerService.createCustomer(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(saved));
    }

 
    @PutMapping("/update/{id}")
    public ResponseEntity<CustomerDTO> update(@PathVariable Integer id, @RequestBody Customer customer) {
        Customer updated = customerService.updateCustomer(id, customer);
        return ResponseEntity.ok(convertToDTO(updated));
    }

  
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Integer id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok("Customer deleted successfully");
    }

    
    @GetMapping("/get/{id}")
    public ResponseEntity<CustomerDTO> getById(@PathVariable Integer id) {
        Customer customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(convertToDTO(customer));
    }

    
    @GetMapping("/getAll")
    public ResponseEntity<List<CustomerDTO>> getAll() {
        List<CustomerDTO> dtos = customerService.getAllCustomers()
                                                .stream()
                                                .map(this::convertToDTO)
                                                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Customer loginRequest) {
        Optional<Customer> customerOpt = customerService.getAllCustomers().stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(loginRequest.getEmail())
                        && c.getPin().equals(loginRequest.getPin()))
                .findFirst();

        if (customerOpt.isPresent()) {
            return ResponseEntity.ok(convertToDTO(customerOpt.get()));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or PIN");
        }
    }
}




