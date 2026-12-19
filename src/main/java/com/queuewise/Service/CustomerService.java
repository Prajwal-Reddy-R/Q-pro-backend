
package com.queuewise.Service;

import com.queuewise.Entity.Customer;
import com.queuewise.Repository.CustomerRepository;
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
    public Optional<Customer> fetchById(Long id) {
        return customerRepository.findById(id);
    }

    // Update customer
    public Customer update(Long id, Customer customer) {
        customer.setId(id);
        return customerRepository.save(customer);
    }

    // Delete customer
    public void delete(Long id) {
        customerRepository.deleteById(id);
    }
}
