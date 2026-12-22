package com.nexgile.factoryiq.service;

import com.nexgile.factoryiq.entity.*;
import com.nexgile.factoryiq.repository.*;
import com.nexgile.factoryiq.security.AppUser;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.nexgile.factoryiq.service.Stats.map;

/** Global search across projects, documents, issues (NCR/RMA) and parts (inventory, BOM, spares). */
@Service
public class SearchService {
    private final ProjectRepository projects;
    private final DocumentRepository documents;
    private final NcrRepository ncrs;
    private final RmaRepository rmas;
    private final InventoryItemRepository inventory;
    private final BomItemRepository bomItems;
    private final SparePartRepository spares;

    public SearchService(ProjectRepository projects, DocumentRepository documents, NcrRepository ncrs, RmaRepository rmas,
                         InventoryItemRepository inventory, BomItemRepository bomItems, SparePartRepository spares) {
        this.projects = projects;
        this.documents = documents;
        this.ncrs = ncrs;
        this.rmas = rmas;
        this.inventory = inventory;
        this.bomItems = bomItems;
        this.spares = spares;
    }

    public Map<String, List<Map<String, Object>>> search(AppUser u, String q) {
        Map<String, List<Map<String, Object>>> out = new LinkedHashMap<>();
        if (q == null || q.trim().length() < 2) return out;
        var page = PageRequest.of(0, 5);
        Map<String, String> none = Map.of();

        List<Map<String, Object>> pj = new ArrayList<>();
        projects.findAll(Specs.build(Project.class, u, q, none), page).forEach(p ->
                pj.add(map("id", p.getId(), "label", p.getName(), "sub", p.getCode() + " • " + p.getStage(), "link", "/projects")));
        out.put("Projects", pj);

        List<Map<String, Object>> docs = new ArrayList<>();
        documents.findAll(Specs.build(Document.class, u, q, none), page).forEach(d ->
                docs.add(map("id", d.getId(), "label", d.getTitle(), "sub", d.getCategory() + " v" + d.getVersion(), "link", "/collaboration")));
        out.put("Documents", docs);

        List<Map<String, Object>> issues = new ArrayList<>();
        ncrs.findAll(Specs.build(Ncr.class, u, q, none), page).forEach(n ->
                issues.add(map("id", n.getId(), "label", n.getNcrNumber() + " " + n.getTitle(), "sub", "NCR • " + n.getStatus(), "link", "/quality")));
        rmas.findAll(Specs.build(Rma.class, u, q, none), page).forEach(r ->
                issues.add(map("id", r.getId(), "label", r.getRmaNumber() + " " + (r.getProduct() == null ? "" : r.getProduct()), "sub", "RMA • " + r.getStatus(), "link", "/aftersales")));
        out.put("Issues", issues);

        List<Map<String, Object>> parts = new ArrayList<>();
        inventory.findAll(Specs.build(InventoryItem.class, u, q, none), page).forEach(i ->
                parts.add(map("id", i.getId(), "label", i.getPartNumber() + " " + (i.getDescription() == null ? "" : i.getDescription()), "sub", "Inventory • on hand " + i.getOnHand(), "link", "/supply")));
        bomItems.findAll(Specs.build(BomItem.class, u, q, none), page).forEach(b ->
                parts.add(map("id", b.getId(), "label", b.getPartNumber() + " " + (b.getDescription() == null ? "" : b.getDescription()), "sub", "BOM item", "link", "/projects")));
        spares.findAll(Specs.build(SparePart.class, u, q, none), page).forEach(s ->
                parts.add(map("id", s.getId(), "label", s.getPartNumber() + " " + s.getName(), "sub", "Spare part • stock " + s.getStockQty(), "link", "/aftersales")));
        out.put("Parts", parts);
        return out;
    }
}
