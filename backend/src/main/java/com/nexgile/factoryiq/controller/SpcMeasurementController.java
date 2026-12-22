package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.SpcMeasurement;
import com.nexgile.factoryiq.repository.SpcMeasurementRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/spc-measurements")
public class SpcMeasurementController extends CrudController<SpcMeasurement> {

    public SpcMeasurementController(SpcMeasurementRepository repository, CrudSupport support) {
        super(repository, SpcMeasurement.class, support);
    }
}
