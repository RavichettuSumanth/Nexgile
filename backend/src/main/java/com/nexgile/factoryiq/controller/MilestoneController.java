package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Milestone;
import com.nexgile.factoryiq.repository.MilestoneRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/milestones")
public class MilestoneController extends CrudController<Milestone> {

    public MilestoneController(MilestoneRepository repository, CrudSupport support) {
        super(repository, Milestone.class, support);
    }
}
