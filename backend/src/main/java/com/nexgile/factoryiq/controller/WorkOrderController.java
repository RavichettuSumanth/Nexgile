package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.WorkOrder;
import com.nexgile.factoryiq.repository.WorkOrderRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController extends CrudController<WorkOrder> {

    public WorkOrderController(WorkOrderRepository repository, CrudSupport support) {
        super(repository, WorkOrder.class, support);
    }
}
