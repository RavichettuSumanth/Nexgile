package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Forecast;
import com.nexgile.factoryiq.repository.ForecastRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/forecasts")
public class ForecastController extends CrudController<Forecast> {

    public ForecastController(ForecastRepository repository, CrudSupport support) {
        super(repository, Forecast.class, support);
    }
}
