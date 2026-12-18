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
    private CustomerRepository customerRepository;

    public Customer insert(Customer customer) {
        return customerRepository.save(customer);
    }

    public List<Customer> insertMany(List<Customer> customers) {
        return customerRepository.saveAll(customers);
    }

    public List<Customer> fetch() {
        return customerRepository.findAll();
    }

    public Optional<Customer> fetchById(Long id) {
        return customerRepository.findById(id);
    }

    public Customer update(Long id, Customer customer) {
        Customer existing = customerRepository.findById(id).orElse(null);
        if (existing != null) {
            if (customer.getPhone() != null) existing.setPhone(customer.getPhone());
            if (customer.getFullName() != null) existing.setFullName(customer.getFullName());
            if (customer.getEmail() != null) existing.setEmail(customer.getEmail());
            if (customer.getDefaultPriorityTier() != null) existing.setDefaultPriorityTier(customer.getDefaultPriorityTier());
            if (customer.getPushEndpoint() != null) existing.setPushEndpoint(customer.getPushEndpoint());
            if (customer.getPushP256dh() != null) existing.setPushP256dh(customer.getPushP256dh());
            if (customer.getPushAuth() != null) existing.setPushAuth(customer.getPushAuth());
            if (customer.getTotalVisits() != null) existing.setTotalVisits(customer.getTotalVisits());
            if (customer.getNoShowCount() != null) existing.setNoShowCount(customer.getNoShowCount());
            return customerRepository.save(existing);
        }
        return null;
    }

    public void delete(Long id) {
        customerRepository.deleteById(id);
    }
}
