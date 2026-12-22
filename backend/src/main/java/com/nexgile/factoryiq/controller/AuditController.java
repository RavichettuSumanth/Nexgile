package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Audit;
import com.nexgile.factoryiq.repository.AuditRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audits")
public class AuditController extends CrudController<Audit> {

    public AuditController(AuditRepository repository, CrudSupport support) {
        super(repository, Audit.class, support);
    }
}
