package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.CommThread;
import com.nexgile.factoryiq.repository.CommThreadRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/communications")
public class CommThreadController extends CrudController<CommThread> {

    public CommThreadController(CommThreadRepository repository, CrudSupport support) {
        super(repository, CommThread.class, support);
    }
}
