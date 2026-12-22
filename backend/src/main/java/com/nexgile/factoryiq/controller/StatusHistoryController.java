package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.StatusHistory;
import com.nexgile.factoryiq.repository.StatusHistoryRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/status-history")
public class StatusHistoryController extends CrudController<StatusHistory> {

    public StatusHistoryController(StatusHistoryRepository repository, CrudSupport support) {
        super(repository, StatusHistory.class, support);
    }

    @Override
    protected boolean readOnly() {
        return true;
    }
}
