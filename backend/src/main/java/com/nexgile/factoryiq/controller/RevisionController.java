package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Revision;
import com.nexgile.factoryiq.repository.RevisionRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/revisions")
public class RevisionController extends CrudController<Revision> {

    public RevisionController(RevisionRepository repository, CrudSupport support) {
        super(repository, Revision.class, support);
    }
}
