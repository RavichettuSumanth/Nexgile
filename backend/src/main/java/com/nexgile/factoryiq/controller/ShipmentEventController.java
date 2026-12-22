package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.ShipmentEvent;
import com.nexgile.factoryiq.repository.ShipmentEventRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shipment-events")
public class ShipmentEventController extends CrudController<ShipmentEvent> {

    public ShipmentEventController(ShipmentEventRepository repository, CrudSupport support) {
        super(repository, ShipmentEvent.class, support);
    }
}
