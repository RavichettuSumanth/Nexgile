package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Supplier;
import com.nexgile.factoryiq.repository.SupplierRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController extends CrudController<Supplier> {

    public SupplierController(SupplierRepository repository, CrudSupport support) {
        super(repository, Supplier.class, support);
    }
}
