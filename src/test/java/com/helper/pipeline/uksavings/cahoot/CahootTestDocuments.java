package com.helper.pipeline.uksavings.cahoot;

import com.helper.util.pdf.Pdf;
import com.helper.util.pdf.text.PdfTextDocument;
import com.helper.util.pdf.text.PdfTextLine;
import com.helper.util.pdf.text.PdfTextLocation;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/** Controlled annual summaries shared by Cahoot source tests. */
final class CahootTestDocuments {
    private static final String HEADING = "Your account summary for 6 April 2025 to 5 April 2026";
    private static final List<String> ACCOUNT_ROWS = List.of(
            "6 April 5 April CAHOOT £0.00 NIL £100.00",
            "Sort Code 123456 Account Number 12345678",
            "6 April 5 April CAHOOT £12.34 NIL £500.00",
            "Sort Code 654321 Account Number 87654321");

    private CahootTestDocuments() {
    }

    static PdfTextDocument summaryDocument() {
        return document(ACCOUNT_ROWS);
    }

    static PdfTextDocument document(List<String> accountRows) {
        List<PdfTextLine> lines = new ArrayList<>();
        lines.add(new PdfTextLine(HEADING, new PdfTextLocation(1, 0)));
        for (String row : accountRows) {
            lines.add(new PdfTextLine(row, new PdfTextLocation(1, lines.size())));
        }
        lines.add(new PdfTextLine("Current account interest rates", new PdfTextLocation(1, lines.size())));
        lines.add(new PdfTextLine(
                "6 April 5 April CAHOOT £999.99 NIL £1,000.00",
                new PdfTextLocation(2, lines.size())));
        return new PdfTextDocument("cahoot-2025-26.pdf", lines);
    }

    static Pdf summaryPdf() throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            addPage(document, List.of(HEADING, ACCOUNT_ROWS.get(0), ACCOUNT_ROWS.get(1),
                    ACCOUNT_ROWS.get(2), ACCOUNT_ROWS.get(3)));
            addPage(document, List.of("Gross interest (before tax)",
                    "6 April 5 April CAHOOT £999.99 NIL £1,000.00"));
            document.save(output);
            return new Pdf(output.toByteArray(), "cahoot-2025-26.pdf");
        }
    }

    private static void addPage(PDDocument document, List<String> lines) throws IOException {
        PDPage page = new PDPage();
        document.addPage(page);
        try (PDPageContentStream content = new PDPageContentStream(document, page)) {
            content.beginText();
            content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
            content.newLineAtOffset(72, 720);
            for (String line : lines) {
                content.showText(line);
                content.newLineAtOffset(0, -18);
            }
            content.endText();
        }
    }
}
