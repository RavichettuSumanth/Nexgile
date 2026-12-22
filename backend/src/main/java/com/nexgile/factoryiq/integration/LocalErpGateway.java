package com.nexgile.factoryiq.integration;

import org.springframework.stereotype.Component;

import java.util.List;

/** Sample-data adapter for ERP: CSV import/export against the local database. Not a live connection. */
@Component
public class LocalErpGateway implements ErpGateway {
    @Override public String system() { return "ERP"; }
    @Override public String mode() { return "LOCAL_CSV"; }
    @Override public boolean connected() { return false; }
    @Override public String description() { return "Orders, purchase orders, invoice summaries, customer master, item master. Demo adapter: sample data + CSV import/export only."; }
    @Override public List<String> resources() { return List.of("purchase-orders", "inventory", "customers", "forecasts"); }
}
