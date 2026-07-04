package com.sharp.modules.report.export;

import com.sharp.modules.report.ReportFormat;
import com.sharp.modules.report.dto.ReportData;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

/** Simple text-laid-out PDF: title, summary key/values, then a plain columnar table. */
@Component
public class PdfReportExporter implements ReportExporter {

    private static final float MARGIN = 50;
    private static final float LINE_HEIGHT = 16;
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight();

    private static final PDType1Font BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private static final PDType1Font ITALIC = new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE);
    private static final PDType1Font REGULAR = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

    @Override
    public ReportFormat format() {
        return ReportFormat.PDF;
    }

    @Override
    public byte[] export(ReportData data) throws IOException {
        try (PDDocument document = new PDDocument()) {
            Cursor cursor = new Cursor(document);

            cursor.write(data.title(), BOLD, 16);
            cursor.write("%s — generated %s".formatted(data.periodLabel(), data.generatedAt()),
                    ITALIC, 10);
            cursor.blank();

            for (var entry : data.summary().entrySet()) {
                cursor.write(entry.getKey() + ":  " + entry.getValue(), REGULAR, 11);
            }
            cursor.blank();

            cursor.write(String.join("   |   ", data.columns()), BOLD, 11);
            for (var row : data.rows()) {
                cursor.write(String.join("   |   ", row), REGULAR, 10);
            }

            cursor.close();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        }
    }

    /** Tracks the current write position and rolls over to a new page as needed. */
    private static class Cursor {
        private final PDDocument document;
        private PDPage page;
        private PDPageContentStream stream;
        private float y;

        Cursor(PDDocument document) throws IOException {
            this.document = document;
            newPage();
        }

        private void newPage() throws IOException {
            if (stream != null) {
                stream.close();
            }
            page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            stream = new PDPageContentStream(document, page);
            y = PAGE_HEIGHT - MARGIN;
        }

        void write(String text, PDType1Font font, int size) throws IOException {
            if (y < MARGIN) {
                newPage();
            }
            stream.beginText();
            stream.setFont(font, size);
            stream.newLineAtOffset(MARGIN, y);
            stream.showText(text.isBlank() ? " " : text);
            stream.endText();
            y -= LINE_HEIGHT;
        }

        void blank() {
            y -= LINE_HEIGHT / 2;
        }

        void close() throws IOException {
            stream.close();
        }
    }
}
