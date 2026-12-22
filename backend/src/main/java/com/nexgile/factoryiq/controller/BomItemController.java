package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.BomItem;
import com.nexgile.factoryiq.repository.BomItemRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bom-items")
public class BomItemController extends CrudController<BomItem> {

    public BomItemController(BomItemRepository repository, CrudSupport support) {
        super(repository, BomItem.class, support);
    }
}
