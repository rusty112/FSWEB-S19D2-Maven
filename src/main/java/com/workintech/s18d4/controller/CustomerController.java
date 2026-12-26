package com.workintech.s18d4.controller;

import com.workintech.s18d4.dto.CustomerResponse;
import com.workintech.s18d4.entity.Customer;
import com.workintech.s18d4.service.CustomerService;
import com.workintech.s18d4.util.ResponseConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;

    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<CustomerResponse> findAll() {
        return customerService.findAll().stream().map(ResponseConverter::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse find(@PathVariable("id") long id) {
        return ResponseConverter.toResponse(findOrThrow(id));
    }

    @PostMapping
    public CustomerResponse save(@RequestBody Customer customer) {
        return ResponseConverter.toResponse(customerService.save(customer));
    }

    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable("id") long id, @RequestBody Customer customer) {
        Customer existing = findOrThrow(id);
        existing.setFirstName(customer.getFirstName());
        existing.setLastName(customer.getLastName());
        existing.setEmail(customer.getEmail());
        existing.setSalary(customer.getSalary());
        if (customer.getAddress() != null) {
            existing.setAddress(customer.getAddress());
        }
        return ResponseConverter.toResponse(customerService.save(existing));
    }

    @DeleteMapping("/{id}")
    public CustomerResponse delete(@PathVariable("id") long id) {
        findOrThrow(id);
        return ResponseConverter.toResponse(customerService.delete(id));
    }

    private Customer findOrThrow(long id) {
        Customer customer = customerService.find(id);
        if (customer == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
        return customer;
    }
}
