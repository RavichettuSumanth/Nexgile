package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.ProductionRecord;
import com.nexgile.factoryiq.repository.ProductionRecordRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/production-records")
public class ProductionRecordController extends CrudController<ProductionRecord> {

    public ProductionRecordController(ProductionRecordRepository repository, CrudSupport support) {
        super(repository, ProductionRecord.class, support);
    }
}
