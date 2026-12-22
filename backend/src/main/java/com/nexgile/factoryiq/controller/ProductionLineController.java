package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.ProductionLine;
import com.nexgile.factoryiq.repository.ProductionLineRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/production-lines")
public class ProductionLineController extends CrudController<ProductionLine> {

    public ProductionLineController(ProductionLineRepository repository, CrudSupport support) {
        super(repository, ProductionLine.class, support);
    }
}
