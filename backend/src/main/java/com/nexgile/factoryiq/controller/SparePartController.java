package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.SparePart;
import com.nexgile.factoryiq.repository.SparePartRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/spare-parts")
public class SparePartController extends CrudController<SparePart> {

    public SparePartController(SparePartRepository repository, CrudSupport support) {
        super(repository, SparePart.class, support);
    }
}
