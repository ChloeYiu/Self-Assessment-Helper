package com.helper.util.pdf.layout;

import com.helper.util.table.TabularCell;
import com.helper.util.table.TabularTable;
import com.helper.util.table.TabularTableBuilder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Converts positioned PDF text inside a declared table region into a logical table.
 *
 * <p>It matches each text box to provider-declared x anchors. It does not know document-specific
 * headings, tax meanings, or how a provider treats continuation rows.</p>
 */
public final class PdfTableExtractor {
    private PdfTableExtractor() {
    }

    /**
     * Extracts a table from the supplied layout according to the provider definition.
     *
     * @param layoutDocument positioned source evidence
     * @param definition selected provider layout definition
     * @return logical table and any non-fatal assignment issues
     */
    public static PdfTableExtractionResult extract(
            PdfLayoutDocument layoutDocument,
            PdfTableDefinition definition
    ) {
        PdfLayoutDocument layout = Objects.requireNonNull(layoutDocument, "layoutDocument");
        PdfTableDefinition tableDefinition = Objects.requireNonNull(definition, "definition");
        Set<PdfTableIssueCode> issueCodes = EnumSet.noneOf(PdfTableIssueCode.class);
        List<ExtractedRow> rows = groupRows(layout, tableDefinition);

        TabularTable table = new TabularTableBuilder<>(
                tableDefinition.name(),
                tableDefinition.columns().stream().map(PdfTableColumnDefinition::name).toList(),
                rows,
                (row, columnName, rowIndex) -> new TabularCell(row.value(columnName)))
                .buildTable();
        rows.forEach(row -> issueCodes.addAll(row.issueCodes()));
        return new PdfTableExtractionResult(table, issueCodes);
    }

    private static List<ExtractedRow> groupRows(
            PdfLayoutDocument layout,
            PdfTableDefinition definition
    ) {
        List<PdfTextBox> boxes = layout.textBoxes().stream()
                .filter(definition.region()::contains)
                .sorted(Comparator.comparing(PdfTextBox::pageNumber)
                        .thenComparing(PdfTextBox::top)
                        .thenComparing(PdfTextBox::left))
                .toList();
        List<List<PdfTextBox>> rowBoxes = new ArrayList<>();
        for (PdfTextBox box : boxes) {
            if (rowBoxes.isEmpty() || !belongsToLastRow(box, rowBoxes.get(rowBoxes.size() - 1), definition.rowTolerance())) {
                rowBoxes.add(new ArrayList<>());
            }
            rowBoxes.get(rowBoxes.size() - 1).add(box);
        }
        return rowBoxes.stream().map(boxesInRow -> extractRow(boxesInRow, definition)).toList();
    }

    private static boolean belongsToLastRow(
            PdfTextBox box,
            List<PdfTextBox> lastRow,
            float rowTolerance
    ) {
        float rowTop = lastRow.get(0).top();
        return Math.abs(box.top() - rowTop) <= rowTolerance;
    }

    private static ExtractedRow extractRow(List<PdfTextBox> boxes, PdfTableDefinition definition) {
        Map<String, StringBuilder> values = new HashMap<>();
        Set<PdfTableIssueCode> issueCodes = EnumSet.noneOf(PdfTableIssueCode.class);
        PdfTableColumnDefinition activeTextColumn = null;

        for (PdfTextBox box : boxes) {
            List<PdfTableColumnDefinition> matches = matchingColumns(box, definition);
            if (matches.size() == 1) {
                PdfTableColumnDefinition column = matches.get(0);
                append(values, column.name(), box.text());
                activeTextColumn = column.bodyAnchor() == PdfBodyAnchor.LEFT ? column : null;
            } else if (matches.size() > 1) {
                issueCodes.add(PdfTableIssueCode.AMBIGUOUS_TEXT_BOX);
                activeTextColumn = null;
            } else if (activeTextColumn != null) {
                append(values, activeTextColumn.name(), box.text());
            } else {
                issueCodes.add(PdfTableIssueCode.UNMATCHED_TEXT_BOX);
            }
        }
        return new ExtractedRow(values, issueCodes);
    }

    private static List<PdfTableColumnDefinition> matchingColumns(
            PdfTextBox box,
            PdfTableDefinition definition
    ) {
        return definition.columns().stream()
                .filter(column -> Math.abs(anchorX(box, column.bodyAnchor()) - column.targetX())
                        <= definition.anchorTolerance())
                .toList();
    }

    private static float anchorX(PdfTextBox box, PdfBodyAnchor bodyAnchor) {
        return switch (bodyAnchor) {
            case LEFT -> box.left();
            case RIGHT -> box.right();
        };
    }

    private static void append(Map<String, StringBuilder> values, String columnName, String text) {
        StringBuilder value = values.computeIfAbsent(columnName, ignored -> new StringBuilder());
        if (!value.isEmpty()) {
            value.append(' ');
        }
        value.append(text);
    }

    private record ExtractedRow(Map<String, StringBuilder> values, Set<PdfTableIssueCode> issueCodes) {
        private String value(String columnName) {
            return Optional.ofNullable(values.get(columnName)).map(StringBuilder::toString).orElse("");
        }
    }
}
