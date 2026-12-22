package com.nexgile.factoryiq.integration;

import java.util.List;
import java.util.Map;

/**
 * Integration port. Real connectors (SAP, a MES, a PLM ...) implement the system-specific interfaces
 * (ErpGateway, MesGateway ...) and replace the local adapters in this package - nothing else changes.
 * IMPORTANT: the adapters shipped here are NOT live connections; they exchange CSV files with the local database.
 */
public interface ExternalSystemGateway {
    String system();

    /** LOCAL_CSV = file exchange with the local database; a real connector would report LIVE. */
    String mode();

    boolean connected();

    String description();

    /** Resource names (URL names) that can be imported/exported through this gateway. */
    List<String> resources();

    default Map<String, Object> describe() {
        return Map.of("system", system(), "mode", mode(), "connected", connected(), "description", description(), "resources", resources());
    }
}
