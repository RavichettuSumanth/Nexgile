package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Operation;
import com.nexgile.factoryiq.repository.OperationRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/operations")
public class OperationController extends CrudController<Operation> {

    public OperationController(OperationRepository repository, CrudSupport support) {
        super(repository, Operation.class, support);
    }
}
