package com.helper.util.pdf.layout;

import static org.junit.Assert.assertEquals;

import java.util.List;
import java.util.Set;
import org.junit.Test;

public class PdfTableExtractorTest {
    @Test
    public void extract_keepsLongLeftAttachedTextAndMatchesRightAttachedAmount() {
        PdfTableExtractionResult result = PdfTableExtractor.extract(
                new PdfLayoutDocument("statement.pdf", List.of(
                        box("08/14/25", 10, 10, 35, 14),
                        box("FPS", 100, 10, 110, 14),
                        box("transfer", 116, 10, 142, 14),
                        box("1.00", 190, 10, 205, 14))),
                tableDefinition());

        assertEquals("08/14/25", result.table().getCell(0, "date").orElseThrow().getRawText());
        assertEquals("FPS transfer", result.table().getCell(0, "description").orElseThrow().getRawText());
        assertEquals("1.00", result.table().getCell(0, "deposit").orElseThrow().getRawText());
        assertEquals(Set.of(), result.issueCodes());
    }

    @Test
    public void extract_returnsDeduplicatedCodesForUnmatchedAndAmbiguousBoxes() {
        PdfTableDefinition definition = new PdfTableDefinition(
                "ambiguous-table",
                new PdfTableDefinition.Region(1, 0, 100),
                List.of(
                        new PdfTableColumnDefinition("first", 100, PdfBodyAnchor.LEFT),
                        new PdfTableColumnDefinition("second", 101, PdfBodyAnchor.LEFT)),
                2,
                2);

        PdfTableExtractionResult result = PdfTableExtractor.extract(
                new PdfLayoutDocument("statement.pdf", List.of(
                        box("ambiguous", 100, 10, 120, 14),
                        box("unmatched", 20, 20, 40, 24))),
                definition);

        assertEquals(Set.of(
                PdfTableIssueCode.AMBIGUOUS_TEXT_BOX,
                PdfTableIssueCode.UNMATCHED_TEXT_BOX), result.issueCodes());
    }

    private static PdfTableDefinition tableDefinition() {
        return new PdfTableDefinition(
                "statement-table",
                new PdfTableDefinition.Region(1, 0, 100),
                List.of(
                        new PdfTableColumnDefinition("date", 10, PdfBodyAnchor.LEFT),
                        new PdfTableColumnDefinition("description", 100, PdfBodyAnchor.LEFT),
                        new PdfTableColumnDefinition("deposit", 205, PdfBodyAnchor.RIGHT)),
                3,
                2);
    }

    private static PdfTextBox box(String text, float left, float top, float right, float bottom) {
        return new PdfTextBox(1, text, left, top, right, bottom);
    }
}
