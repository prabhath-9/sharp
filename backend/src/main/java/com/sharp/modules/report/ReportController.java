package com.sharp.modules.report;

import com.sharp.common.response.ApiResponse;
import com.sharp.modules.report.dto.ReportData;
import com.sharp.modules.report.export.ReportExporterFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Reports", description = "Daily/weekly/monthly operations reports with PDF/Excel/CSV export")
public class ReportController {

    private static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final ReportService reportService;
    private final ReportExporterFactory exporterFactory;

    @GetMapping("/daily")
    @Operation(summary = "Daily operations report (JSON, for on-screen display)")
    public ApiResponse<ReportData> daily() {
        return ApiResponse.ok(reportService.generate(ReportPeriod.DAILY));
    }

    @GetMapping("/weekly")
    @Operation(summary = "Weekly operations report (JSON)")
    public ApiResponse<ReportData> weekly() {
        return ApiResponse.ok(reportService.generate(ReportPeriod.WEEKLY));
    }

    @GetMapping("/monthly")
    @Operation(summary = "Monthly operations report (JSON)")
    public ApiResponse<ReportData> monthly() {
        return ApiResponse.ok(reportService.generate(ReportPeriod.MONTHLY));
    }

    @GetMapping("/export")
    @Operation(summary = "Export a report as a PDF, Excel or CSV file")
    public ResponseEntity<byte[]> export(
            @RequestParam ReportPeriod period,
            @RequestParam ReportFormat format) throws IOException {
        ReportData data = reportService.generate(period);
        byte[] fileBytes = exporterFactory.get(format).export(data);

        String filename = "sharp-report-%s-%s.%s".formatted(
                period.name().toLowerCase(), java.time.LocalDateTime.now().format(FILE_STAMP), format.extension());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(format.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(fileBytes);
    }
}
