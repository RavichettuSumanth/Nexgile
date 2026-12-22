package com.nexgile.factoryiq.integration;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.ReportService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Lists the integration points and their honest status, and runs CSV imports through the chosen gateway. */
@RestController
@RequestMapping("/api/integrations")
public class IntegrationController {
    private final List<ExternalSystemGateway> gateways;
    private final ReportService reports;

    public IntegrationController(List<ExternalSystemGateway> gateways, ReportService reports) {
        this.gateways = gateways;
        this.reports = reports;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.ok(gateways.stream().map(ExternalSystemGateway::describe).toList());
    }

    @PostMapping("/import")
    public ApiResponse<Map<String, Object>> importCsv(@RequestParam String system, @RequestParam String resource,
                                                      @RequestParam MultipartFile file, @AuthenticationPrincipal AppUser user) throws IOException {
        ExternalSystemGateway g = gateways.stream().filter(x -> x.system().equals(system)).findFirst()
                .orElseThrow(() -> ApiException.badRequest("Unknown system " + system));
        if (!g.resources().contains(resource)) throw ApiException.badRequest(system + " does not handle '" + resource + "'");
        return ApiResponse.ok("Import finished (" + g.mode() + ")", reports.importCsv(resource, user, new String(file.getBytes(), StandardCharsets.UTF_8)));
    }
}
