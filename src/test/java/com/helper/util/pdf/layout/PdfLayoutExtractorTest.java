package com.helper.util.pdf.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helper.util.pdf.Pdf;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.Test;

public class PdfLayoutExtractorTest {
    @Test
    public void extract_returnsPositionedTextBoxes() throws IOException {
        PdfLayoutDocument layout = PdfLayoutExtractor.extract(samplePdf());

        assertEquals("layout-sample.pdf", layout.sourceName());
        assertEquals(1, layout.textBoxes().size());
        PdfTextBox textBox = layout.textBoxes().getFirst();
        assertEquals(1, textBox.pageNumber());
        assertEquals("Interest Credit", textBox.text());
        assertTrue(textBox.left() > 0);
        assertTrue(textBox.right() > textBox.left());
        assertTrue(textBox.bottom() > textBox.top());
    }

    private static Pdf samplePdf() throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(72, 720);
                content.showText("Interest Credit");
                content.endText();
            }
            document.save(output);
            return new Pdf(output.toByteArray(), "layout-sample.pdf");
        }
    }
}
