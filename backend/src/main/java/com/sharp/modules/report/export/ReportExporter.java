package com.sharp.modules.report.export;

import com.sharp.modules.report.ReportFormat;
import com.sharp.modules.report.dto.ReportData;
import java.io.IOException;

/** Strategy: renders a {@link ReportData} into a specific downloadable file format. */
public interface ReportExporter {

    ReportFormat format();

    byte[] export(ReportData data) throws IOException;
}
