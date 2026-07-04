package com.sharp.modules.report.export;

import com.sharp.modules.report.ReportFormat;
import com.sharp.modules.report.dto.ReportData;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CsvReportExporter implements ReportExporter {

    @Override
    public ReportFormat format() {
        return ReportFormat.CSV;
    }

    @Override
    public byte[] export(ReportData data) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (Writer writer = new OutputStreamWriter(out, StandardCharsets.UTF_8)) {
            writer.write(escape(data.title()) + "\n");
            writer.write(escape(data.periodLabel()) + ",generated " + data.generatedAt() + "\n\n");

            for (Map.Entry<String, String> entry : data.summary().entrySet()) {
                writer.write(escape(entry.getKey()) + "," + escape(entry.getValue()) + "\n");
            }
            writer.write("\n");

            writer.write(String.join(",", data.columns().stream().map(this::escape).toList()) + "\n");
            for (var row : data.rows()) {
                writer.write(String.join(",", row.stream().map(this::escape).toList()) + "\n");
            }
        }
        return out.toByteArray();
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuoting = value.contains(",") || value.contains("\"") || value.contains("\n");
        String escaped = value.replace("\"", "\"\"");
        return needsQuoting ? "\"" + escaped + "\"" : escaped;
    }
}
