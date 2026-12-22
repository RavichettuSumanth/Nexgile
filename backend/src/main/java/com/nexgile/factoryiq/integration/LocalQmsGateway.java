package com.nexgile.factoryiq.integration;

import org.springframework.stereotype.Component;

import java.util.List;

/** Sample-data adapter for QMS / Lab systems: CSV import/export against the local database. Not a live connection. */
@Component
public class LocalQmsGateway implements QmsGateway {
    @Override public String system() { return "QMS / Lab systems"; }
    @Override public String mode() { return "LOCAL_CSV"; }
    @Override public boolean connected() { return false; }
    @Override public String description() { return "NCR/CAPA, audits, certifications, test artifacts. Demo adapter: sample data + CSV import/export only."; }
    @Override public List<String> resources() { return List.of("ncr", "capa", "audits", "certifications", "test-results", "spc-measurements"); }
}
