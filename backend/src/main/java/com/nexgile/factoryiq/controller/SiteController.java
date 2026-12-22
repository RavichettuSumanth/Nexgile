package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Site;
import com.nexgile.factoryiq.repository.SiteRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sites")
public class SiteController extends CrudController<Site> {

    public SiteController(SiteRepository repository, CrudSupport support) {
        super(repository, Site.class, support);
    }
}
