package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.ProductionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/production")
public class ProductionController {
    private final ProductionService service;

    public ProductionController(ProductionService service) {
        this.service = service;
    }

    /** Site-wise (siteId) or all-sites production dashboard. Line detail is only returned to internal users. */
    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview(@RequestParam(required = false) Long siteId, @AuthenticationPrincipal AppUser user) {
        return ApiResponse.ok(service.overview(user, siteId));
    }
}
