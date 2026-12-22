package com.nexgile.factoryiq.integration;

import org.springframework.stereotype.Component;

import java.util.List;

/** Sample-data adapter for PLM / Engineering: CSV import/export against the local database. Not a live connection. */
@Component
public class LocalPlmGateway implements PlmGateway {
    @Override public String system() { return "PLM / Engineering"; }
    @Override public String mode() { return "LOCAL_CSV"; }
    @Override public boolean connected() { return false; }
    @Override public String description() { return "BOMs, ECO/ECR, drawings, specifications, revisions. Demo adapter: sample data + CSV import/export only."; }
    @Override public List<String> resources() { return List.of("boms", "bom-items", "ecos", "revisions"); }
}
