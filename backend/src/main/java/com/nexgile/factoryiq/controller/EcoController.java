package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Eco;
import com.nexgile.factoryiq.repository.EcoRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ecos")
public class EcoController extends CrudController<Eco> {

    public EcoController(EcoRepository repository, CrudSupport support) {
        super(repository, Eco.class, support);
    }
}
