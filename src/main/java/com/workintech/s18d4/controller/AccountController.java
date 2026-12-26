package com.workintech.s18d4.controller;

import com.workintech.s18d4.dto.AccountResponse;
import com.workintech.s18d4.entity.Account;
import com.workintech.s18d4.entity.Customer;
import com.workintech.s18d4.service.AccountService;
import com.workintech.s18d4.service.CustomerService;
import com.workintech.s18d4.util.ResponseConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/account")
public class AccountController {

    private final AccountService accountService;
    private final CustomerService customerService;

    @Autowired
    public AccountController(AccountService accountService, CustomerService customerService) {
        this.accountService = accountService;
        this.customerService = customerService;
    }

    @GetMapping
    public List<AccountResponse> findAll() {
        return accountService.findAll().stream().map(ResponseConverter::toResponse).toList();
    }

    @GetMapping("/{id}")
    public AccountResponse find(@PathVariable("id") long id) {
        return ResponseConverter.toResponse(findAccountOrThrow(id));
    }

    @PostMapping("/{customerId}")
    public AccountResponse save(@PathVariable("customerId") long customerId, @RequestBody Account account) {
        account.setCustomer(findCustomerOrThrow(customerId));
        return ResponseConverter.toResponse(accountService.save(account));
    }

    @PutMapping("/{customerId}")
    public AccountResponse update(@PathVariable("customerId") long customerId, @RequestBody Account account) {
        Customer customer = findCustomerOrThrow(customerId);
        Account existing = customer.getAccounts().stream()
                .filter(item -> item.getId() == account.getId())
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Account " + account.getId() + " not found for customer: " + customerId));
        existing.setAccountName(account.getAccountName());
        existing.setMoneyAmount(account.getMoneyAmount());
        existing.setCustomer(customer);
        return ResponseConverter.toResponse(accountService.save(existing));
    }

    @DeleteMapping("/{id}")
    public AccountResponse delete(@PathVariable("id") long id) {
        findAccountOrThrow(id);
        return ResponseConverter.toResponse(accountService.delete(id));
    }

    private Account findAccountOrThrow(long id) {
        Account account = accountService.find(id);
        if (account == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found: " + id);
        }
        return account;
    }

    private Customer findCustomerOrThrow(long id) {
        Customer customer = customerService.find(id);
        if (customer == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
        return customer;
    }
}
