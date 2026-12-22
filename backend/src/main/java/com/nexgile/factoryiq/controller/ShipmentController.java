package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Shipment;
import com.nexgile.factoryiq.repository.ShipmentRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController extends CrudController<Shipment> {

    public ShipmentController(ShipmentRepository repository, CrudSupport support) {
        super(repository, Shipment.class, support);
    }
}
