
package com.queuewise.controller;

import com.queuewise.entity.Customer;
import com.queuewise.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    CustomerService customerService;


    @PostMapping("/insert")
    public Customer insert(@RequestBody Customer customer) {
        return customerService.insert(customer);
    }


    @PostMapping("/insertmany")
    public List<Customer> insertMany(@RequestBody List<Customer> customers) {
        return customerService.insertMany(customers);
    }


    @GetMapping("/fetch")
    public List<Customer> fetch() {
        return customerService.fetch();
    }


    @GetMapping("/fetchbyid/{id}")
    public Optional<Customer> fetchById(@PathVariable Integer id) {
        return customerService.fetchById(id);
    }


    @PutMapping("/update/{id}")
    public Customer update(@PathVariable Integer id, @RequestBody Customer customer) {
        return customerService.update(id, customer);
    }


    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        customerService.delete(id);
        return "Customer deleted successfully";
    }
}

