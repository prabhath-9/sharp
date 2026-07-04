package com.sharp.modules.report;

import com.sharp.modules.report.dto.ReportData;

public interface ReportService {

    ReportData generate(ReportPeriod period);
}
