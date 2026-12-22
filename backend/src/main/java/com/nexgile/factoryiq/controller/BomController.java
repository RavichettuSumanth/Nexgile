package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Bom;
import com.nexgile.factoryiq.repository.BomRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/boms")
public class BomController extends CrudController<Bom> {

    public BomController(BomRepository repository, CrudSupport support) {
        super(repository, Bom.class, support);
    }
}
