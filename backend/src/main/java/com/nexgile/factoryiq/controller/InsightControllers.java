package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Read-only analytics endpoints. Each service computes its numbers from the rows the caller may see. */
public class InsightControllers {

    @RestController
    @RequestMapping("/api/quality")
    public static class QualityController {
        private final QualityService service;

        public QualityController(QualityService service) {
            this.service = service;
        }

        @GetMapping("/overview")
        public ApiResponse<Map<String, Object>> overview(@AuthenticationPrincipal AppUser u) {
            return ApiResponse.ok(service.overview(u));
        }

        @GetMapping("/spc/characteristics")
        public ApiResponse<List<String>> characteristics(@AuthenticationPrincipal AppUser u) {
            return ApiResponse.ok(service.characteristics(u));
        }

        @GetMapping("/spc")
        public ApiResponse<Map<String, Object>> spc(@RequestParam String characteristic, @RequestParam(required = false) Long projectId,
                                                    @AuthenticationPrincipal AppUser u) {
            return ApiResponse.ok(service.spc(u, characteristic, projectId));
        }
    }

    @RestController
    @RequestMapping("/api/supply")
    public static class SupplyController {
        private final SupplyService service;

        public SupplyController(SupplyService service) {
            this.service = service;
        }

        @GetMapping("/overview")
        public ApiResponse<Map<String, Object>> overview(@AuthenticationPrincipal AppUser u) {
            return ApiResponse.ok(service.overview(u));
        }
    }

    @RestController
    @RequestMapping("/api/aftersales")
    public static class AfterSalesController {
        private final AfterSalesService service;

        public AfterSalesController(AfterSalesService service) {
            this.service = service;
        }

        @GetMapping("/overview")
        public ApiResponse<Map<String, Object>> overview(@AuthenticationPrincipal AppUser u) {
            return ApiResponse.ok(service.overview(u));
        }
    }

    @RestController
    @RequestMapping("/api/analytics")
    public static class AnalyticsController {
        private final AnalyticsService service;

        public AnalyticsController(AnalyticsService service) {
            this.service = service;
        }

        @GetMapping("/executive")
        public ApiResponse<Map<String, Object>> executive(@AuthenticationPrincipal AppUser u) {
            return ApiResponse.ok(service.executive(u));
        }

        @GetMapping("/insights")
        public ApiResponse<List<Map<String, Object>>> insights(@AuthenticationPrincipal AppUser u) {
            return ApiResponse.ok(service.insights(u));
        }
    }

    @RestController
    @RequestMapping("/api/search")
    public static class SearchController {
        private final SearchService service;

        public SearchController(SearchService service) {
            this.service = service;
        }

        @GetMapping
        public ApiResponse<Map<String, List<Map<String, Object>>>> search(@RequestParam String q, @AuthenticationPrincipal AppUser u) {
            return ApiResponse.ok(service.search(u, q));
        }
    }
}
