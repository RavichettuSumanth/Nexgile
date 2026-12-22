package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.SparePartOrder;
import com.nexgile.factoryiq.repository.SparePartOrderRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import com.nexgile.factoryiq.security.AppUser;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/spare-part-orders")
public class SparePartOrderController extends CrudController<SparePartOrder> {

    public SparePartOrderController(SparePartOrderRepository repository, CrudSupport support) {
        super(repository, SparePartOrder.class, support);
    }

    @Override
    protected boolean externalCanUpdate() {
        return false;
    }

    @Override
    protected void beforeSave(SparePartOrder o, AppUser user) {
        if (o.getId() == null && user.external()) o.setStatus("ORDERED");
    }
}
