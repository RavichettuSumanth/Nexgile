package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.AuditFinding;
import com.nexgile.factoryiq.repository.AuditFindingRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-findings")
public class AuditFindingController extends CrudController<AuditFinding> {

    public AuditFindingController(AuditFindingRepository repository, CrudSupport support) {
        super(repository, AuditFinding.class, support);
    }
}
