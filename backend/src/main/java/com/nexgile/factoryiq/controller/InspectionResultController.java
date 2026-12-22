package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.InspectionResult;
import com.nexgile.factoryiq.repository.InspectionResultRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inspections")
public class InspectionResultController extends CrudController<InspectionResult> {

    public InspectionResultController(InspectionResultRepository repository, CrudSupport support) {
        super(repository, InspectionResult.class, support);
    }
}
