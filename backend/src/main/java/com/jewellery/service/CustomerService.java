package com.jewellery.service;

import com.jewellery.model.Customer;
import com.jewellery.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Add new customer
    public Customer createCustomer(Customer customer) {
        // Prevent duplicate phone numbers
        customerRepository.findByPhone(customer.getPhone())
                .ifPresent(existing -> {
                    throw new RuntimeException("Customer already exists with this phone number");
                });
        return customerRepository.save(customer);
    }

    // Update existing customer
    public Customer updateCustomer(String id, Customer customer) {
        // Check if customer exists
        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Check for duplicate phone number (excluding current customer)
        customerRepository.findByPhone(customer.getPhone())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new RuntimeException("Customer already exists with this phone number");
                    }
                });

        // Update fields
        existingCustomer.setName(customer.getName());
        existingCustomer.setPhone(customer.getPhone());
        existingCustomer.setEmail(customer.getEmail());
        existingCustomer.setAddress(customer.getAddress());
        existingCustomer.setCity(customer.getCity());
        // active status typically not updated here unless specified

        return customerRepository.save(existingCustomer);
    }

    // Get all active customers
    public List<Customer> getAllCustomers() {
        return customerRepository.findByActiveTrue();
    }

    // Get customer by ID
    public Optional<Customer> getCustomerById(String id) {
        return customerRepository.findById(id);
    }

    // Soft delete customer
    public void deactivateCustomer(String id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        customer.setActive(false);
        customerRepository.save(customer);
    }
}
