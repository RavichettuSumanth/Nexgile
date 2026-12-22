package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.EightD;
import com.nexgile.factoryiq.repository.EightDRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eight-d")
public class EightDController extends CrudController<EightD> {

    public EightDController(EightDRepository repository, CrudSupport support) {
        super(repository, EightD.class, support);
    }
}
