package com.helper.ingestion.transaction.citi;

import com.helper.config.CurrencyCode;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.util.pdf.Pdf;
import com.helper.util.pdf.layout.PdfLayoutDocument;
import com.helper.util.pdf.layout.PdfLayoutExtractor;
import com.helper.util.pdf.layout.PdfTableDefinition;
import com.helper.util.pdf.layout.PdfTableExtractionResult;
import com.helper.util.pdf.layout.PdfTableExtractor;
import com.helper.util.pdf.layout.PdfTextBox;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Maps positioned Citi statement text into recognised Transaction Activities tables. */
public final class CitiStatementMapper {
    private static final String ISSUE_SOURCE = "citi-statement-mapper";
    private static final float ROW_TOLERANCE = 3;
    private static final float ANCHOR_TOLERANCE = 15;
    private static final Pattern INTEREST_BOOSTER_ACCOUNT = Pattern.compile(
            "^Citi Interest Booster\\s+(?<account>\\d+)\\s+(?<currency>[A-Z]{3})(?:\\s+.*)?$");
    private static final Pattern TIME_DEPOSIT_ACCOUNT = Pattern.compile(
            "^Time Deposit\\s+(?<account>\\d+).*$");
    private static final Pattern DATE = Pattern.compile("\\d{2}/\\d{2}/\\d{2}");

    public CitiStatementMappingResult mapPdf(Pdf pdf) {
        Pdf source = Objects.requireNonNull(pdf, "pdf");
        try {
            return mapLayout(source, PdfLayoutExtractor.extract(source));
        } catch (IOException exception) {
            return new CitiStatementMappingResult(List.of(), List.of(new Issue(
                    CitiIssueCode.STATEMENT_UNREADABLE, IssueSeverity.ERROR, ISSUE_SOURCE,
                    Map.of("fileName", source.getFileName(), "message", exception.getMessage()))));
        }
    }

    private CitiStatementMappingResult mapLayout(Pdf source, PdfLayoutDocument layout) {
        List<VisualRow> rows = visualRows(layout);
        List<CitiTransactionTable> tables = new ArrayList<>();
        List<Issue> issues = new ArrayList<>();
        AccountSection section = AccountSection.none();
        for (int index = 0; index < rows.size(); index++) {
            Optional<AccountSection> recognisedSection = accountSection(rows.get(index).text());
            if (recognisedSection.isPresent()) {
                section = recognisedSection.get();
            } else if (isAccountHeading(rows.get(index).text())) {
                section = AccountSection.none();
            }
            if (!CitiNames.Tables.TRANSACTION_ACTIVITIES.equals(rows.get(index).text())) {
                continue;
            }
            Optional<TableBounds> bounds = findTableBounds(rows, index + 1, section);
            if (bounds.isEmpty()) {
                issues.add(unrecognisedTableIssue(source, rows.get(index), section));
                continue;
            }
            PdfTableExtractionResult extracted = PdfTableExtractor.extract(
                    bounds.get().tableLayout(layout.sourceName(), section.tableType()),
                    CitiTableLayouts.forType(section.tableType()).definition(
                            bounds.get().region(), ANCHOR_TOLERANCE, ROW_TOLERANCE));
            tables.add(new CitiTransactionTable(
                    extracted.table(), source, section.accountReference(), section.currencyCode()));
            if (!extracted.issueCodes().isEmpty()) {
                issues.add(layoutIssue(source, section));
            }
            index = bounds.get().lastIndex();
        }
        return new CitiStatementMappingResult(tables, issues);
    }

    private static Optional<TableBounds> findTableBounds(List<VisualRow> rows, int start, AccountSection section) {
        if (section.tableType() == null) {
            return Optional.empty();
        }

        List<VisualRow> selected = new ArrayList<>();
        for (int index = start; index < rows.size(); index++) {
            VisualRow row = rows.get(index);

            // Starts a transaction when its required columns match the table's fixed anchors.
            if (isPrimaryRow(row, section.tableType())) {
                selected.add(row);
            }
            // Adds a description-only line to the transaction found immediately before it.
            else if (!selected.isEmpty() && isContinuationRow(row, section.tableType())) {
                selected.add(row);
            }
            // Stops at Closing Balance, Total, narrative text, or another non-table row.
            else if (!selected.isEmpty()) {
                return Optional.of(new TableBounds(selected, index - 1));
            }
            // A later account/table heading means this Transaction Activities section had no valid rows.
            else if (isAccountHeading(row.text())
                    || CitiNames.Tables.TRANSACTION_ACTIVITIES.equals(row.text())) {
                return Optional.empty();
            }
        }

        if (selected.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new TableBounds(selected, rows.size() - 1));
    }

    private static List<VisualRow> visualRows(PdfLayoutDocument layout) {
        List<VisualRow> rows = new ArrayList<>();
        for (PdfTextBox box : layout.textBoxes().stream().sorted(Comparator.comparing(PdfTextBox::pageNumber)
                .thenComparing(PdfTextBox::top).thenComparing(PdfTextBox::left)).toList()) {
            if (rows.isEmpty() || !rows.get(rows.size() - 1).sameLine(box)) {
                rows.add(new VisualRow(box));
            } else {
                rows.get(rows.size() - 1).add(box);
            }
        }
        return rows;
    }

    private static Optional<AccountSection> accountSection(String text) {
        Matcher interest = INTEREST_BOOSTER_ACCOUNT.matcher(text);
        if (interest.matches()) {
            return Optional.of(new AccountSection(
                    interest.group("account"),
                    CurrencyCode.parse(interest.group("currency"), "Citi Interest Booster"),
                    CitiTableLayouts.Type.INTEREST_BOOSTER));
        }
        Matcher deposit = TIME_DEPOSIT_ACCOUNT.matcher(text);
        if (deposit.matches()) {
            return Optional.of(new AccountSection(
                    deposit.group("account"), null, CitiTableLayouts.Type.TIME_DEPOSIT));
        }
        return Optional.empty();
    }

    private static boolean isAccountHeading(String text) {
        return text.startsWith("Citi ") || text.startsWith("Time Deposit ");
    }

    private static Issue unrecognisedTableIssue(Pdf source, VisualRow row, AccountSection section) {
        return new Issue(CitiIssueCode.TRANSACTION_TABLE_UNRECOGNIZED, IssueSeverity.ERROR, ISSUE_SOURCE,
                Map.of("fileName", source.getFileName(), "accountReference", section.accountReference(), "page", String.valueOf(row.pageNumber())));
    }

    private static Issue layoutIssue(Pdf source, AccountSection section) {
        return new Issue(CitiIssueCode.TABLE_LAYOUT_UNRESOLVED, IssueSeverity.ERROR, ISSUE_SOURCE,
                Map.of("fileName", source.getFileName(), "accountReference", section.accountReference()));
    }

    private record AccountSection(
            String accountReference,
            CurrencyCode currencyCode,
            CitiTableLayouts.Type tableType
    ) {
        private static AccountSection none() {
            return new AccountSection("", null, null);
        }
    }

    private static boolean isPrimaryRow(VisualRow row, CitiTableLayouts.Type tableType) {
        return switch (tableType) {
            case INTEREST_BOOSTER -> row.hasDateAt(45) && row.hasDateAt(96);
            case TIME_DEPOSIT -> row.textAt(45).filter(CitiStatementMapper::isSupportedCurrency)
                    .isPresent()
                    && row.hasDateAt(145);
        };
    }

    private static boolean isSupportedCurrency(String value) {
        try {
            CurrencyCode.parse(value, "Citi Time Deposit");
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static boolean isContinuationRow(VisualRow row, CitiTableLayouts.Type tableType) {
        return tableType == CitiTableLayouts.Type.INTEREST_BOOSTER
                && !row.hasBoxAt(45)
                && !row.hasBoxAt(96)
                && row.hasBoxAt(145);
    }

    private static final class VisualRow {
        private final List<PdfTextBox> boxes = new ArrayList<>();
        private VisualRow(PdfTextBox box) {
            boxes.add(box);
        }

        private void add(PdfTextBox box) {
            boxes.add(box);
        }

        private boolean sameLine(PdfTextBox box) {
            PdfTextBox first = boxes.get(0);
            return first.pageNumber() == box.pageNumber()
                    && Math.abs(first.top() - box.top()) <= ROW_TOLERANCE;
        }

        private int pageNumber() {
            return boxes.get(0).pageNumber();
        }

        private String text() {
            return boxes.stream()
                    .sorted(Comparator.comparing(PdfTextBox::left))
                    .map(PdfTextBox::text)
                    .collect(java.util.stream.Collectors.joining(" "));
        }

        private boolean hasBoxAt(float x) {
            return boxes.stream().anyMatch(box -> Math.abs(box.left() - x) <= ANCHOR_TOLERANCE);
        }

        private Optional<String> textAt(float x) {
            return boxes.stream()
                    .filter(box -> Math.abs(box.left() - x) <= ANCHOR_TOLERANCE)
                    .map(PdfTextBox::text)
                    .findFirst();
        }

        private boolean hasDateAt(float x) {
            return textAt(x).filter(value -> DATE.matcher(value).matches()).isPresent();
        }

        private float top() {
            return boxes.stream().map(PdfTextBox::top).min(Float::compare).orElseThrow();
        }

        private float bottom() {
            return boxes.stream().map(PdfTextBox::bottom).max(Float::compare).orElseThrow();
        }

        private List<PdfTextBox> boxes() {
            return List.copyOf(boxes);
        }
    }

    private record TableBounds(List<VisualRow> rows, int lastIndex) {
        private PdfLayoutDocument tableLayout(String sourceName, CitiTableLayouts.Type tableType) {
            List<PdfTextBox> boxes = new ArrayList<>();
            VisualRow primaryRow = null;
            for (VisualRow row : rows) {
                if (isPrimaryRow(row, tableType)) {
                    primaryRow = row;
                    boxes.addAll(row.boxes());
                } else if (primaryRow != null) {
                    for (PdfTextBox box : row.boxes()) {
                        float offset = box.top() - row.top() + 1;
                        boxes.add(new PdfTextBox(box.pageNumber(), box.text(), box.left(),
                                primaryRow.top() + offset, box.right(), primaryRow.bottom() + offset));
                    }
                }
            }
            return new PdfLayoutDocument(sourceName, boxes);
        }

        private PdfTableDefinition.Region region() {
            Map<Integer, List<VisualRow>> pages = rows.stream()
                    .collect(java.util.stream.Collectors.groupingBy(VisualRow::pageNumber));
            return new PdfTableDefinition.Region(pages.entrySet().stream()
                    .map(entry -> new PdfTableDefinition.Region.PageBounds(
                            entry.getKey(),
                            entry.getValue().stream().map(VisualRow::top)
                                    .min(Float::compare).orElseThrow(),
                            entry.getValue().stream().map(VisualRow::bottom)
                                    .max(Float::compare).orElseThrow()))
                    .toList());
        }
    }
}
