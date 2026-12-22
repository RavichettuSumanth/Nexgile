package com.nexgile.factoryiq.integration;

import org.springframework.stereotype.Component;

import java.util.List;

/** Sample-data adapter for MES / Shop floor: CSV import/export against the local database. Not a live connection. */
@Component
public class LocalMesGateway implements MesGateway {
    @Override public String system() { return "MES / Shop floor"; }
    @Override public String mode() { return "LOCAL_CSV"; }
    @Override public boolean connected() { return false; }
    @Override public String description() { return "Work order progress, machine/test results, yields, timestamps. Demo adapter: sample data + CSV import/export only."; }
    @Override public List<String> resources() { return List.of("work-orders", "operations", "production-records", "inspections"); }
}
