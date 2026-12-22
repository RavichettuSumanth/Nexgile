package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Capa;
import com.nexgile.factoryiq.repository.CapaRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/capa")
public class CapaController extends CrudController<Capa> {

    public CapaController(CapaRepository repository, CrudSupport support) {
        super(repository, Capa.class, support);
    }
}
