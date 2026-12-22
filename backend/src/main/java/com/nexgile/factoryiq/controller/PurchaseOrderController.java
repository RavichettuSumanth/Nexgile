package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.PurchaseOrder;
import com.nexgile.factoryiq.repository.PurchaseOrderRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController extends CrudController<PurchaseOrder> {

    public PurchaseOrderController(PurchaseOrderRepository repository, CrudSupport support) {
        super(repository, PurchaseOrder.class, support);
    }
}
