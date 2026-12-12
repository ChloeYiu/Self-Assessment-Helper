package com.helper.ingestion.transaction.citi;

import com.helper.util.pdf.Pdf;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/** Small controlled Citi PDFs shared by statement-mapper tests. */
final class CitiTestPdfs {
    private CitiTestPdfs() {
    }

    static Pdf interestBoosterPdf() throws IOException {
        return interestBoosterPdf("citi-interest-booster.pdf");
    }

    static Pdf interestBoosterAndTimeDepositPdf() throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                drawInterestBoosterTable(content, true);
                text(content, "Time Deposit 94570760", 45, 600);
                text(content, "Transaction Activities", 45, 580);
                text(content, "HKD", 45, 560);
                text(content, "000002", 76, 560);
                text(content, "04/02/25", 145, 560);
                rightText(content, "372,500.00", 282, 560);
                rightText(content, "377,243.71", 367, 560);
                rightText(content, "4,743.71", 452, 560);
                text(content, "Normal Redemption", 456, 560);
            }
            document.save(output);
            return new Pdf(output.toByteArray(), "citi-time-deposit.pdf");
        }
    }

    static Pdf unsupportedTransactionTablePdf() throws IOException {
        return pdf("unsupported-citi-table.pdf", List.of(
                "Citi Other Account 12345678 HKD",
                "Transaction Activities",
                "01/01/26 01/01/26 Example activity 1.00 2.00"));
    }

    private static Pdf interestBoosterPdf(String fileName) throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                drawInterestBoosterTable(content, false);
            }
            document.save(output);
            return new Pdf(output.toByteArray(), fileName);
        }
    }

    private static void drawInterestBoosterTable(
            PDPageContentStream content,
            boolean includeTimeDepositTransfer
    ) throws IOException {
        text(content, "Citi Interest Booster 51948230 HKD", 45, 720);
        text(content, "Transaction Activities", 45, 700);
        text(content, "09/30/25", 45, 680);
        text(content, "09/30/25", 96, 680);
        text(content, "Interest Credit (SEP)", 145, 680);
        rightText(content, "0.04", 463, 680);
        rightText(content, "95.97", 543, 680);
        text(content, "10/02/25", 45, 660);
        text(content, "10/02/25", 96, 660);
        text(content, "Bonus Interest Cr", 145, 660);
        text(content, "BIMY62510020044910", 258, 660);
        rightText(content, "0.02", 463, 660);
        rightText(content, "95.99", 543, 660);
        if (includeTimeDepositTransfer) {
            text(content, "10/02/25", 45, 640);
            text(content, "10/02/25", 96, 640);
            text(content, "0094570760RGPL000002", 145, 640);
        }
    }

    private static Pdf pdf(String fileName, List<String> lines) throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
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
            document.save(output);
            return new Pdf(output.toByteArray(), fileName);
        }
    }

    private static void text(PDPageContentStream content, String value, float x, float y) throws IOException {
        content.beginText();
        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
        content.newLineAtOffset(x, y);
        content.showText(value);
        content.endText();
    }

    private static void rightText(PDPageContentStream content, String value, float right, float y)
            throws IOException {
        PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        float width = font.getStringWidth(value) / 1000 * 12;
        text(content, value, right - width, y);
    }
}
