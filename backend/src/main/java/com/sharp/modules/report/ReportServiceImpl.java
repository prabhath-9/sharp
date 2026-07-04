package com.sharp.modules.report;

import com.sharp.modules.analytics.AnalyticsService;
import com.sharp.modules.analytics.dto.AdmissionTrendPoint;
import com.sharp.modules.analytics.dto.DashboardOverview;
import com.sharp.modules.analytics.dto.WaitingTimeStats;
import com.sharp.modules.report.dto.ReportData;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final AnalyticsService analyticsService;

    @Override
    public ReportData generate(ReportPeriod period) {
        List<AdmissionTrendPoint> trend = analyticsService.admissionDischargeTrend(period.days());
        DashboardOverview overview = analyticsService.overview();
        WaitingTimeStats waiting = analyticsService.waitingTime();

        long periodAdmissions = trend.stream().mapToLong(AdmissionTrendPoint::admissions).sum();
        long periodDischarges = trend.stream().mapToLong(AdmissionTrendPoint::discharges).sum();

        Map<String, String> summary = new LinkedHashMap<>();
        summary.put("Period", "%s (last %d day%s)".formatted(period.label(), period.days(), period.days() == 1 ? "" : "s"));
        summary.put("Admissions in period", String.valueOf(periodAdmissions));
        summary.put("Discharges in period", String.valueOf(periodDischarges));
        summary.put("Total patients (all-time)", String.valueOf(overview.totalPatients()));
        summary.put("Active patients", String.valueOf(overview.activePatients()));
        summary.put("Total doctors", String.valueOf(overview.totalDoctors()));
        summary.put("Total departments", String.valueOf(overview.totalDepartments()));
        summary.put("Emergency cases waiting now", String.valueOf(waiting.currentQueueSize()));
        summary.put("Avg current emergency wait (min)", "%.0f".formatted(waiting.currentQueueAverageMinutes()));

        List<String> columns = List.of("Date", "Admissions", "Discharges");
        List<List<String>> rows = trend.stream()
                .map(t -> List.of(t.date().toString(), String.valueOf(t.admissions()), String.valueOf(t.discharges())))
                .toList();

        return new ReportData("Hospital Operations Report", period.label(), LocalDateTime.now(), summary, columns, rows);
    }
}
