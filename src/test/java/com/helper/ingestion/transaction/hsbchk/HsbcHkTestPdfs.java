package com.helper.ingestion.transaction.hsbchk;

import com.helper.util.pdf.Pdf;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/** Controlled HSBC PDFs shared by ingestion tests. */
final class HsbcHkTestPdfs {
    private HsbcHkTestPdfs() {
    }

    static Pdf hkdSavingsPdf() throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                text(content, "31 October 2025", 40, 750);
                text(content, HsbcHkNames.AccountSections.HKD_SAVINGS, 40, 700);
                text(content, HsbcHkNames.TransactionColumns.DATE, 40, 680);
                text(content, HsbcHkNames.TransactionColumns.DETAILS, 110, 680);
                text(content, HsbcHkNames.TransactionColumns.DEPOSIT, 300, 680);
                text(content, HsbcHkNames.TransactionColumns.WITHDRAWAL, 380, 680);
                text(content, HsbcHkNames.TransactionColumns.BALANCE, 480, 680);
                text(content, "31 Oct", 40, 660);
                text(content, HsbcHkNames.CREDIT_INTEREST, 110, 660);
                rightText(content, "6.47", 335, 660);
                rightText(content, "106.47", 520, 660);
            }
            document.save(output);
            return new Pdf(output.toByteArray(), "hsbc-hkd-savings.pdf");
        }
    }

    static Pdf statementPdf(String fileName, boolean timeDeposit) throws IOException {
        return statementPdf(fileName, timeDeposit, "133,666.47");
    }

    static Pdf statementPdf(String fileName, boolean timeDeposit, String projectedTotal) throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                text(content, "31 October 2025", 40, 750);
                if (timeDeposit) {
                    text(content, HsbcHkNames.AccountSections.TIME_DEPOSITS, 40, 700);
                    text(content, "Deposit", 40, 680);
                    text(content, "Currency", 90, 680);
                    text(content, "Principal Amount", 150, 680);
                    text(content, "Interest", 250, 680);
                    text(content, "Principal + Interest", 450, 680);
                    text(content, "Maturity Date", 330, 660);
                    text(content, "0001", 40, 640);
                    text(content, "USD", 90, 640);
                    rightText(content, "129,339.00", 235, 640);
                    rightText(content, "3.300000%", 295, 640);
                    text(content, "9 Sep 2025 /", 330, 640);
                    rightText(content, projectedTotal, 540, 640);
                    text(content, "9 Sep 2026", 330, 630);
                } else {
                    text(content, "Other account", 40, 700);
                }
            }
            document.save(output);
            return new Pdf(output.toByteArray(), fileName);
        }
    }

    private static void text(PDPageContentStream content, String value, float x, float y) throws IOException {
        content.beginText();
        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
        content.newLineAtOffset(x, y);
        content.showText(value);
        content.endText();
    }

    private static void rightText(PDPageContentStream content, String value, float right, float y)
            throws IOException {
        PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        text(content, value, right - font.getStringWidth(value) / 1000 * 10, y);
    }
}
