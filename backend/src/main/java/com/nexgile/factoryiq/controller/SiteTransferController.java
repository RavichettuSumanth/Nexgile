package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.SiteTransfer;
import com.nexgile.factoryiq.repository.SiteTransferRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/site-transfers")
public class SiteTransferController extends CrudController<SiteTransfer> {

    public SiteTransferController(SiteTransferRepository repository, CrudSupport support) {
        super(repository, SiteTransfer.class, support);
    }
}
