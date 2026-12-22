package com.nexgile.factoryiq.security;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The permission matrix: which role may open which module, and where external users may write.
 * Module keys match the sidebar items in the React app.
 */
public final class RoleAccess {
    private RoleAccess() {
    }

    private static final Set<String> ALL = Set.of("dashboard", "projects", "production", "quality", "supply",
            "aftersales", "collab", "analytics", "notifications", "users", "settings");

    /** role code -> modules */
    private static final Map<String, Set<String>> MODULES = Map.ofEntries(
            Map.entry("ADMIN", ALL),
            // external roles
            Map.entry("CUSTOMER", Set.of("dashboard", "projects", "production", "quality", "supply", "aftersales", "collab", "analytics", "notifications", "settings")),
            Map.entry("ENGINEERING", Set.of("dashboard", "projects", "quality", "collab", "notifications", "settings")),
            Map.entry("SUPPLY_CHAIN", Set.of("dashboard", "projects", "supply", "collab", "notifications", "settings")),
            Map.entry("QUALITY", Set.of("dashboard", "projects", "production", "quality", "collab", "notifications", "settings")),
            Map.entry("PROGRAM_MGR", Set.of("dashboard", "projects", "production", "supply", "collab", "analytics", "notifications", "settings")),
            Map.entry("AFTER_SALES", Set.of("dashboard", "supply", "aftersales", "collab", "notifications", "settings")),
            // internal roles
            Map.entry("ACCOUNT_TEAM", Set.of("dashboard", "projects", "production", "quality", "supply", "aftersales", "collab", "analytics", "notifications", "settings")),
            Map.entry("PROD_PLANNING", Set.of("dashboard", "projects", "production", "supply", "collab", "analytics", "notifications", "settings")),
            Map.entry("MFG_OPS", Set.of("dashboard", "projects", "production", "quality", "collab", "notifications", "settings")),
            Map.entry("QUALITY_ENG", Set.of("dashboard", "projects", "production", "quality", "collab", "analytics", "notifications", "settings")),
            Map.entry("LOGISTICS", Set.of("dashboard", "supply", "collab", "notifications", "settings")),
            Map.entry("SERVICE_REPAIR", Set.of("dashboard", "supply", "aftersales", "collab", "notifications", "settings")));

    /** first URL segment after /api -> module */
    private static final Map<String, String> SEGMENT_MODULE = Map.ofEntries(
            Map.entry("dashboard", "dashboard"),
            Map.entry("programs", "projects"), Map.entry("projects", "projects"), Map.entry("milestones", "projects"),
            Map.entry("work-orders", "projects"), Map.entry("operations", "projects"), Map.entry("stage-gates", "projects"),
            Map.entry("boms", "projects"), Map.entry("bom-items", "projects"), Map.entry("ecos", "projects"),
            Map.entry("test-results", "projects"), Map.entry("status-history", "projects"),
            Map.entry("production", "production"), Map.entry("production-records", "production"),
            Map.entry("production-lines", "production"), Map.entry("inspections", "production"),
            Map.entry("site-transfers", "production"),
            Map.entry("quality", "quality"), Map.entry("ncr", "quality"), Map.entry("capa", "quality"),
            Map.entry("eight-d", "quality"), Map.entry("audits", "quality"), Map.entry("audit-findings", "quality"),
            Map.entry("certifications", "quality"), Map.entry("calibrations", "quality"),
            Map.entry("spc-measurements", "quality"),
            Map.entry("supply", "supply"), Map.entry("suppliers", "supply"), Map.entry("purchase-orders", "supply"),
            Map.entry("inventory", "supply"), Map.entry("shipments", "supply"), Map.entry("shipment-events", "supply"),
            Map.entry("forecasts", "supply"),
            Map.entry("aftersales", "aftersales"), Map.entry("rma", "aftersales"), Map.entry("repairs", "aftersales"),
            Map.entry("warranty", "aftersales"), Map.entry("spare-parts", "aftersales"),
            Map.entry("spare-part-orders", "aftersales"), Map.entry("eol-notices", "aftersales"),
            Map.entry("documents", "collab"), Map.entry("revisions", "collab"), Map.entry("approvals", "collab"),
            Map.entry("communications", "collab"), Map.entry("comm-messages", "collab"), Map.entry("knowledge", "collab"),
            Map.entry("attachments", "collab"),
            Map.entry("analytics", "analytics"), Map.entry("reports", "analytics"),
            Map.entry("notifications", "notifications"),
            Map.entry("users", "users"), Map.entry("roles", "users"),
            Map.entry("customers", "users"), Map.entry("sites", "users"));

    /** Endpoints every logged-in user may call (no module needed). */
    private static final Set<String> COMMON = Set.of("search", "saved-views", "saved-reports", "integrations", "lookups");

    /** Endpoints where external (customer-side) users may create/update data. Everything else is read-only for them. */
    private static final Set<String> EXTERNAL_WRITE = Set.of("rma", "spare-part-orders", "communications",
            "comm-messages", "documents", "attachments", "forecasts", "approvals", "warranty", "saved-views",
            "saved-reports", "notifications", "reports");
    private static final Set<String> EXTERNAL_DELETE = Set.of("saved-views", "saved-reports", "attachments", "comm-messages");

    public static String moduleFor(String segment) {
        return SEGMENT_MODULE.get(segment);
    }

    public static List<String> modulesFor(String roleCode) {
        return List.copyOf(MODULES.getOrDefault(roleCode, Set.of("dashboard", "notifications")));
    }

    public static boolean canOpen(AppUser u, String segment) {
        if (COMMON.contains(segment)) return true;
        if (segment.equals("sites")) return true;                    // site names are shown everywhere
        if (segment.equals("customers")) return u.internal();        // customer list is staff-only
        String module = SEGMENT_MODULE.get(segment);
        if (module == null) return false;
        return MODULES.getOrDefault(u.roleCode(), Set.of()).contains(module);
    }

    public static boolean canWrite(AppUser u, String segment, String httpMethod) {
        if (u.internal()) {
            // within internal staff, only the admin manages users / master data
            return !(segment.equals("users") || segment.equals("roles") || segment.equals("customers") || segment.equals("sites")) || u.admin();
        }
        return "DELETE".equals(httpMethod) ? EXTERNAL_DELETE.contains(segment) : EXTERNAL_WRITE.contains(segment);
    }
}
