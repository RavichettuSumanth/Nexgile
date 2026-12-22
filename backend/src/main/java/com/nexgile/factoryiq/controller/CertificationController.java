package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.entity.Certification;
import com.nexgile.factoryiq.repository.CertificationRepository;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/certifications")
public class CertificationController extends CrudController<Certification> {

    public CertificationController(CertificationRepository repository, CrudSupport support) {
        super(repository, Certification.class, support);
    }
}
