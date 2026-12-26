package com.workintech.s18d4.util;

import com.workintech.s18d4.dto.AccountResponse;
import com.workintech.s18d4.dto.CustomerResponse;
import com.workintech.s18d4.entity.Account;
import com.workintech.s18d4.entity.Customer;

public class ResponseConverter {

    private ResponseConverter() {
    }

    public static CustomerResponse toResponse(Customer customer) {
        return customer == null
                ? null
                : new CustomerResponse(customer.getId(), customer.getEmail(), customer.getSalary());
    }

    public static AccountResponse toResponse(Account account) {
        return new AccountResponse(account.getId(), account.getAccountName(), account.getMoneyAmount(),
                toResponse(account.getCustomer()));
    }
}
