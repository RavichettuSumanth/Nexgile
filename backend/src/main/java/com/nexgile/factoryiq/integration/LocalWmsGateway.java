package com.nexgile.factoryiq.integration;

import org.springframework.stereotype.Component;

import java.util.List;

/** Sample-data adapter for WMS / Logistics: CSV import/export against the local database. Not a live connection. */
@Component
public class LocalWmsGateway implements WmsGateway {
    @Override public String system() { return "WMS / Logistics"; }
    @Override public String mode() { return "LOCAL_CSV"; }
    @Override public boolean connected() { return false; }
    @Override public String description() { return "Inventory, movements, shipments, tracking events. Demo adapter: sample data + CSV import/export only."; }
    @Override public List<String> resources() { return List.of("inventory", "shipments", "shipment-events"); }
}
