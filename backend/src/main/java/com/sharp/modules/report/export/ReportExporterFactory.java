package com.sharp.modules.report.export;

import com.sharp.modules.report.ReportFormat;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Factory: resolves the right {@link ReportExporter} bean for a requested format. */
@Component
public class ReportExporterFactory {

    private final Map<ReportFormat, ReportExporter> exporters;

    public ReportExporterFactory(List<ReportExporter> exporterBeans) {
        this.exporters = exporterBeans.stream()
                .collect(Collectors.toMap(ReportExporter::format, Function.identity()));
    }

    public ReportExporter get(ReportFormat format) {
        ReportExporter exporter = exporters.get(format);
        if (exporter == null) {
            throw new IllegalStateException("No report exporter registered for format " + format);
        }
        return exporter;
    }
}
