package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.CommMessage;
import com.nexgile.factoryiq.repository.CommMessageRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comm-messages")
public class CommMessageController extends CrudController<CommMessage> {

    public CommMessageController(CommMessageRepository repository, CrudSupport support) {
        super(repository, CommMessage.class, support);
    }
}
