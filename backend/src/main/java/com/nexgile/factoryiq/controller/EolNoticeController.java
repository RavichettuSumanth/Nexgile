package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.EolNotice;
import com.nexgile.factoryiq.repository.EolNoticeRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eol-notices")
public class EolNoticeController extends CrudController<EolNotice> {

    public EolNoticeController(EolNoticeRepository repository, CrudSupport support) {
        super(repository, EolNotice.class, support);
    }
}
