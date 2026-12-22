package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Ncr;
import com.nexgile.factoryiq.repository.NcrRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ncr")
public class NcrController extends CrudController<Ncr> {

    public NcrController(NcrRepository repository, CrudSupport support) {
        super(repository, Ncr.class, support);
    }
}
