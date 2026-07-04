package com.sharp.modules.report.export;

import com.sharp.modules.report.ReportFormat;
import com.sharp.modules.report.dto.ReportData;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

@Component
public class ExcelReportExporter implements ReportExporter {

    @Override
    public ReportFormat format() {
        return ReportFormat.EXCEL;
    }

    @Override
    public byte[] export(ReportData data) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet(data.periodLabel() + " Report");

            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            CellStyle boldStyle = workbook.createCellStyle();
            boldStyle.setFont(boldFont);

            int rowIdx = 0;
            rowIdx = writeTitledCell(sheet, rowIdx, data.title(), boldStyle);
            rowIdx = writeTitledCell(sheet, rowIdx,
                    "%s — generated %s".formatted(data.periodLabel(), data.generatedAt()), null);
            rowIdx++;

            for (var entry : data.summary().entrySet()) {
                Row row = sheet.createRow(rowIdx++);
                setCell(row, 0, entry.getKey(), boldStyle);
                setCell(row, 1, entry.getValue(), null);
            }
            rowIdx++;

            Row header = sheet.createRow(rowIdx++);
            for (int c = 0; c < data.columns().size(); c++) {
                setCell(header, c, data.columns().get(c), boldStyle);
            }
            for (var dataRow : data.rows()) {
                Row row = sheet.createRow(rowIdx++);
                for (int c = 0; c < dataRow.size(); c++) {
                    setCell(row, c, dataRow.get(c), null);
                }
            }

            for (int c = 0; c < Math.max(2, data.columns().size()); c++) {
                sheet.autoSizeColumn(c);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private int writeTitledCell(XSSFSheet sheet, int rowIdx, String text, CellStyle style) {
        Row row = sheet.createRow(rowIdx);
        setCell(row, 0, text, style);
        return rowIdx + 1;
    }

    private void setCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        if (style != null) {
            cell.setCellStyle(style);
        }
    }
}
