package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.CalibrationRecord;
import com.nexgile.factoryiq.repository.CalibrationRecordRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calibrations")
public class CalibrationRecordController extends CrudController<CalibrationRecord> {

    public CalibrationRecordController(CalibrationRecordRepository repository, CrudSupport support) {
        super(repository, CalibrationRecord.class, support);
    }
}
