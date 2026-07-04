package com.sharp.modules.report.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** A generic tabular report: a headline summary plus a data table, exportable as-is. */
public record ReportData(
        String title,
        String periodLabel,
        LocalDateTime generatedAt,
        Map<String, String> summary,
        List<String> columns,
        List<List<String>> rows
) {}
