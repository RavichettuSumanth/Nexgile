package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.TestResult;
import com.nexgile.factoryiq.repository.TestResultRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test-results")
public class TestResultController extends CrudController<TestResult> {

    public TestResultController(TestResultRepository repository, CrudSupport support) {
        super(repository, TestResult.class, support);
    }
}
