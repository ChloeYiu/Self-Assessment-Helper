package com.helper.util.pdf.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

public class PdfVisualRowTest {
    @Test
    public void group_usesSuppliedRowToleranceAndKeepsPagesSeparate() {
        PdfLayoutDocument layout = new PdfLayoutDocument("statement.pdf", List.of(
                new PdfTextBox(1, "Amount", 100, 10, 140, 14),
                new PdfTextBox(1, "Date", 10, 12, 35, 16),
                new PdfTextBox(1, "Next", 10, 20, 35, 24),
                new PdfTextBox(2, "Other page", 10, 10, 70, 14)));

        List<PdfVisualRow> rows = PdfVisualRow.group(layout, 2.5f);

        assertEquals(3, rows.size());
        assertEquals("Date Amount", rows.get(0).text());
        assertEquals(1, rows.get(0).pageNumber());
        assertEquals(2, rows.get(2).pageNumber());
        assertEquals(4, PdfVisualRow.group(layout, 1.5f).size());
    }

    @Test
    public void coordinateLookupsUseTheSuppliedAnchorTolerance() {
        PdfVisualRow row = PdfVisualRow.group(new PdfLayoutDocument("statement.pdf", List.of(
                new PdfTextBox(1, "Date", 10, 10, 30, 14),
                new PdfTextBox(1, " 6.47 ", 100, 10, 140, 14))), 2).get(0);

        assertEquals("6.47", row.textAt(102, 2).orElseThrow());
        assertEquals("6.47", row.textEndingAt(138, 2).orElseThrow());
        assertEquals(10, row.leftOf("Date"), 0);
        assertEquals(140, row.rightOf("6.47"), 0);
        assertTrue(row.hasBoxAt(102, 2));
        assertFalse(row.hasBoxAt(103, 2));
    }
}
