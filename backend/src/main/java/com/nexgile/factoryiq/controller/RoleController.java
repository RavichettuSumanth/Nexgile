package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Role;
import com.nexgile.factoryiq.repository.RoleRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
public class RoleController extends CrudController<Role> {

    public RoleController(RoleRepository repository, CrudSupport support) {
        super(repository, Role.class, support);
    }
}
