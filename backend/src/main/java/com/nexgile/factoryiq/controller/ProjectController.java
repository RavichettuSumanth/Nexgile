package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Project;
import com.nexgile.factoryiq.repository.ProjectRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
public class ProjectController extends CrudController<Project> {

    public ProjectController(ProjectRepository repository, CrudSupport support) {
        super(repository, Project.class, support);
    }
}
