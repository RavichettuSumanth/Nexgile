package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.CustomerAccount;
import com.nexgile.factoryiq.repository.CustomerAccountRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerAccountController extends CrudController<CustomerAccount> {

    public CustomerAccountController(CustomerAccountRepository repository, CrudSupport support) {
        super(repository, CustomerAccount.class, support);
    }
}
