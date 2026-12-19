
package com.queuewise.Controller;

import com.queuewise.Entity.Customer;
import com.queuewise.Service.CustomerService;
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
    public Optional<Customer> fetchById(@PathVariable Long id) {
        return customerService.fetchById(id);
    }

    @PutMapping("/update/{id}")
    public Customer update(@PathVariable Long id, @RequestBody Customer customer) {
        return customerService.update(id, customer);
    }

    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        customerService.delete(id);
        return "Customer deleted successfully";
    }
}
