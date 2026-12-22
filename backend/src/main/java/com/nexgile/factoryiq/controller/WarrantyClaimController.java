package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.WarrantyClaim;
import com.nexgile.factoryiq.repository.WarrantyClaimRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import com.nexgile.factoryiq.security.AppUser;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/warranty")
public class WarrantyClaimController extends CrudController<WarrantyClaim> {

    public WarrantyClaimController(WarrantyClaimRepository repository, CrudSupport support) {
        super(repository, WarrantyClaim.class, support);
    }

    @Override
    protected boolean externalCanUpdate() {
        return false;
    }

    @Override
    protected void beforeSave(WarrantyClaim c, AppUser user) {
        if (c.getId() == null && user.external()) c.setStatus("SUBMITTED");   // customers cannot pre-approve their own claim
    }
}
