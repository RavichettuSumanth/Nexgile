package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Program;
import com.nexgile.factoryiq.repository.ProgramRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/programs")
public class ProgramController extends CrudController<Program> {

    public ProgramController(ProgramRepository repository, CrudSupport support) {
        super(repository, Program.class, support);
    }
}
