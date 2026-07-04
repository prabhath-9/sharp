package com.sharp.modules.analytics;

import com.sharp.common.response.ApiResponse;
import com.sharp.modules.analytics.dto.DashboardOverview;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Live hospital operations analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/overview")
    @Operation(summary = "Dashboard KPIs: patients, doctors, departments, trends (any authenticated role)")
    public ApiResponse<DashboardOverview> overview() {
        return ApiResponse.ok(analyticsService.overview());
    }
}
