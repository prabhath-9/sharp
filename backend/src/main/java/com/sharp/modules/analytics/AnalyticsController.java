package com.sharp.modules.analytics;

import com.sharp.common.response.ApiResponse;
import com.sharp.modules.analytics.dto.AdmissionTrendPoint;
import com.sharp.modules.analytics.dto.DashboardOverview;
import com.sharp.modules.analytics.dto.DepartmentLoadDetail;
import com.sharp.modules.analytics.dto.DoctorWorkloadSummary;
import com.sharp.modules.analytics.dto.PatientTrendPoint;
import com.sharp.modules.analytics.dto.ResourceUtilization;
import com.sharp.modules.analytics.dto.WaitingTimeStats;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    @GetMapping("/patient-trends")
    @Operation(summary = "New-patient registration trend over a range of days (default 30)")
    public ApiResponse<List<PatientTrendPoint>> patientTrends(
            @RequestParam(defaultValue = "30") int days) {
        return ApiResponse.ok(analyticsService.patientTrend(days));
    }

    @GetMapping("/doctor-workload")
    @Operation(summary = "Today's appointment load for every doctor")
    public ApiResponse<List<DoctorWorkloadSummary>> doctorWorkload() {
        return ApiResponse.ok(analyticsService.doctorWorkload());
    }

    @GetMapping("/department-load")
    @Operation(summary = "Per-department staffing and bed occupancy")
    public ApiResponse<List<DepartmentLoadDetail>> departmentLoad() {
        return ApiResponse.ok(analyticsService.departmentLoad());
    }

    @GetMapping("/waiting-time")
    @Operation(summary = "Current emergency queue average wait + historical average by severity")
    public ApiResponse<WaitingTimeStats> waitingTime() {
        return ApiResponse.ok(analyticsService.waitingTime());
    }

    @GetMapping("/resource-utilization")
    @Operation(summary = "Utilization percentage per resource type")
    public ApiResponse<List<ResourceUtilization>> resourceUtilization() {
        return ApiResponse.ok(analyticsService.resourceUtilization());
    }

    @GetMapping("/admission-discharge-trends")
    @Operation(summary = "Daily admission vs. discharge counts over a range of days (default 14)")
    public ApiResponse<List<AdmissionTrendPoint>> admissionDischargeTrends(
            @RequestParam(defaultValue = "14") int days) {
        return ApiResponse.ok(analyticsService.admissionDischargeTrend(days));
    }
}
