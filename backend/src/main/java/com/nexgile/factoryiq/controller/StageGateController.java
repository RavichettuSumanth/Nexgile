package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.StageGate;
import com.nexgile.factoryiq.repository.StageGateRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stage-gates")
public class StageGateController extends CrudController<StageGate> {

    public StageGateController(StageGateRepository repository, CrudSupport support) {
        super(repository, StageGate.class, support);
    }
}
