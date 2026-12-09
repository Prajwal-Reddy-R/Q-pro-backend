
package com.queuewise.service;

import com.queuewise.entity.Customer;
import com.queuewise.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    @Autowired
    CustomerRepository customerRepository;

    // Insert customer
    public Customer insert(Customer customer) {
        return customerRepository.save(customer);
    }

    // Insert multiple customers
    public List<Customer> insertMany(List<Customer> customers) {
        return customerRepository.saveAll(customers);
    }

    // Fetch all customers
    public List<Customer> fetch() {
        return customerRepository.findAll();
    }

    // Fetch customer by ID
    public Optional<Customer> fetchById(Integer id) {
        return customerRepository.findById(id);
    }

    // Update customer
    public Customer update(Integer id, Customer customer) {
        customer.setId(id);
        return customerRepository.save(customer);
    }

    // Delete customer
    public void delete(Integer id) {
        customerRepository.deleteById(id);
    }
}

