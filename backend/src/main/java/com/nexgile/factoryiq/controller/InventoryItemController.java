package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.InventoryItem;
import com.nexgile.factoryiq.repository.InventoryItemRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryItemController extends CrudController<InventoryItem> {

    public InventoryItemController(InventoryItemRepository repository, CrudSupport support) {
        super(repository, InventoryItem.class, support);
    }
}
