package com.helper.ingestion.transaction.hsbchk;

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
import com.helper.util.pdf.layout.PdfVisualRow;
import com.helper.util.table.TabularTable;
import com.helper.util.table.TabularTableBuilder;
import com.helper.util.table.TabularCell;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Maps the three supported HSBC Hong Kong layouts into statement tables. */
public final class HsbcHkStatementMapper {
    private static final String ISSUE_SOURCE = "hsbc-hk-statement-mapper";
    private static final float ROW_TOLERANCE = 2.5f;
    private static final float ANCHOR_TOLERANCE = 12f;
    private static final Pattern STATEMENT_DATE = Pattern.compile("\\b\\d{1,2} [A-Za-z]+ \\d{4}\\b");
    private static final Pattern TRANSACTION_DATE = Pattern.compile("\\d{1,2} [A-Za-z]{3}");
    private static final Pattern DETAILS_AND_AMOUNT = Pattern.compile(
            "(?<details>.+?)\\s+(?<amount>\\d[\\d,]*\\.\\d{2})");
    private static final DateTimeFormatter FULL_DATE = DateTimeFormatter.ofPattern("d MMMM uuuu", Locale.ENGLISH);

    /** Reads one statement; unresolved layouts become issues rather than interest facts. */
    public HsbcHkStatementMappingResult mapPdf(Pdf pdf) {
        Objects.requireNonNull(pdf, "pdf");
        try {
            return mapLayout(pdf, PdfLayoutExtractor.extract(pdf));
        } catch (IOException exception) {
            return new HsbcHkStatementMappingResult(List.of(), List.of(issue(
                    HsbcHkIssueCode.STATEMENT_UNREADABLE, pdf, "message", exception.getMessage())));
        }
    }

    private HsbcHkStatementMappingResult mapLayout(Pdf pdf, PdfLayoutDocument layout) {
        List<Issue> issues = new ArrayList<>();
        List<HsbcHkTransactionTable> tables = new ArrayList<>();
        Optional<LocalDate> statementDate = statementDate(layout);
        if (statementDate.isEmpty()) {
            return new HsbcHkStatementMappingResult(List.of(), List.of(issue(
                    HsbcHkIssueCode.TRANSACTION_TABLE_UNRECOGNIZED, pdf, "reason", "statement date missing")));
        }

        List<PdfVisualRow> rows = PdfVisualRow.group(layout, ROW_TOLERANCE);
        boolean foundSection = false;
        for (int index = 0; index < rows.size(); index++) {
            HsbcHkTableLayouts.Type section = HsbcHkTableLayouts.Type.fromHeading(rows.get(index).text());
            if (section == null) {
                continue;
            }
            foundSection = true;
            int endIndex = nextSectionIndex(rows, index + 1);
            if (section == HsbcHkTableLayouts.Type.TIME_DEPOSIT) {
                mapTimeDeposits(pdf, rows.subList(index + 1, endIndex), statementDate.get(), tables, issues);
            } else {
                mapSavingsSection(pdf, layout, rows.subList(index, endIndex), section,
                        statementDate.get(), tables, issues);
            }
            index = endIndex - 1;
        }
        if (!foundSection) {
            issues.add(issue(HsbcHkIssueCode.TRANSACTION_TABLE_UNRECOGNIZED, pdf,
                    "reason", "supported savings section missing"));
        }
        return new HsbcHkStatementMappingResult(tables, issues);
    }

    private static void mapSavingsSection(Pdf pdf, PdfLayoutDocument layout, List<PdfVisualRow> rows,
            HsbcHkTableLayouts.Type section, LocalDate statementDate,
            List<HsbcHkTransactionTable> tables, List<Issue> issues) {
        Optional<PdfVisualRow> header = rows.subList(1, rows.size()).stream()
                .filter(row -> row.pageNumber() == rows.get(0).pageNumber())
                .filter(row -> row.top() - rows.get(0).top() < 25)
                .filter(row -> row.hasText(HsbcHkNames.TransactionColumns.DETAILS))
                .findFirst();
        if (header.isEmpty() || !hasRequiredSavingsHeaders(section, header.get())) {
            issues.add(issue(HsbcHkIssueCode.TRANSACTION_TABLE_UNRECOGNIZED, pdf,
                    "section", section.heading()));
            return;
        }

        List<PdfTextBox> selected = new ArrayList<>();
        CurrencyCode accountCurrency = section == HsbcHkTableLayouts.Type.HKD_SAVINGS ? CurrencyCode.HKD : null;
        for (PdfVisualRow row : rows.subList(1, rows.size())) {
            if (row.pageNumber() != header.get().pageNumber() || row.top() <= header.get().top()) {
                continue;
            }
            Optional<String> currencyText = section == HsbcHkTableLayouts.Type.FOREIGN_CURRENCY_SAVINGS
                    ? row.textAt(currencyAnchor(header.get()), ANCHOR_TOLERANCE) : Optional.empty();
            if (section == HsbcHkTableLayouts.Type.FOREIGN_CURRENCY_SAVINGS && currencyText.isPresent()
                    && currencyText.get().matches("[A-Z]{3}")) {
                try {
                    accountCurrency = CurrencyCode.parse(currencyText.get(), "HSBC foreign savings");
                } catch (IllegalArgumentException exception) {
                    issues.add(issue(HsbcHkIssueCode.TABLE_LAYOUT_UNRESOLVED, pdf,
                            "currency", currencyText.get()));
                    accountCurrency = null;
                }
            }
            if (row.textAt(header.get().leftOf(HsbcHkNames.TransactionColumns.DATE), ANCHOR_TOLERANCE).filter(date -> TRANSACTION_DATE.matcher(date).matches())
                    .isEmpty()) {
                continue;
            }
            if (accountCurrency == null) {
                issues.add(issue(HsbcHkIssueCode.TABLE_LAYOUT_UNRESOLVED, pdf,
                        "reason", "transaction currency missing"));
                continue;
            }
            List<PdfTextBox> mapped = section == HsbcHkTableLayouts.Type.FOREIGN_CURRENCY_SAVINGS
                    ? splitForeignAmounts(row.boxes(), header.get()) : row.boxes();
            if (mapped == null) {
                issues.add(issue(HsbcHkIssueCode.TABLE_LAYOUT_UNRESOLVED, pdf,
                        "reason", "merged amount does not match a numeric column"));
                continue;
            }
            selected.addAll(mapped);
            if (section == HsbcHkTableLayouts.Type.FOREIGN_CURRENCY_SAVINGS && currencyText.isEmpty()) {
                selected.add(new PdfTextBox(row.pageNumber(), accountCurrency.name(),
                        currencyAnchor(header.get()), row.top(), currencyAnchor(header.get()) + 12, row.bottom()));
            }
        }
        PdfTableDefinition definition = HsbcHkTableLayouts.savingsDefinition(section, header.get().boxes(),
                new PdfTableDefinition.Region(header.get().pageNumber(), header.get().top(),
                        selected.stream().map(PdfTextBox::bottom)
                                .max(Float::compare).orElse(header.get().bottom()) + 1),
                ANCHOR_TOLERANCE, ROW_TOLERANCE);
        PdfTableExtractionResult extracted = PdfTableExtractor.extract(
                new PdfLayoutDocument(layout.sourceName(), selected), definition);
        if (!extracted.issueCodes().isEmpty()) {
            issues.add(issue(HsbcHkIssueCode.TABLE_LAYOUT_UNRESOLVED, pdf,
                    "section", section.heading()));
            return;
        }
        tables.add(new HsbcHkTransactionTable(extracted.table(), pdf, section, statementDate));
    }

    private static void mapTimeDeposits(Pdf pdf, List<PdfVisualRow> rows, LocalDate statementDate,
            List<HsbcHkTransactionTable> tables, List<Issue> issues) {
        Optional<PdfVisualRow> header = rows.stream().filter(row -> row.hasText("Principal Amount")
                && row.hasText("Principal + Interest")).findFirst();
        Optional<PdfVisualRow> secondHeader = rows.stream().filter(row -> row.hasText("Maturity Date"))
                .findFirst();
        if (header.isEmpty() || secondHeader.isEmpty()) {
            issues.add(issue(HsbcHkIssueCode.TIME_DEPOSIT_UNRESOLVED, pdf,
                    "reason", "Time Deposits headings missing"));
            return;
        }
        HsbcHkTableLayouts.TimeDepositAnchors anchors;
        try {
            anchors = HsbcHkTableLayouts.timeDepositAnchors(
                    header.get().boxes(), secondHeader.get().boxes());
        } catch (IllegalArgumentException exception) {
            issues.add(issue(HsbcHkIssueCode.TIME_DEPOSIT_UNRESOLVED, pdf,
                    "reason", exception.getMessage()));
            return;
        }
        List<Map<String, String>> depositRows = new ArrayList<>();
        for (int index = 0; index < rows.size(); index++) {
            PdfVisualRow row = rows.get(index);
            String depositNumber = row.textAt(anchors.depositNumber(), ANCHOR_TOLERANCE).orElse("");
            if (!depositNumber.matches("\\d{4,}")) {
                continue;
            }
            PdfVisualRow next = index + 1 < rows.size() ? rows.get(index + 1) : null;
            String maturityDate = next != null && next.pageNumber() == row.pageNumber()
                    && next.top() - row.top() <= 12 ? next.textAt(anchors.date(), ANCHOR_TOLERANCE).orElse("") : "";
            depositRows.add(Map.of(
                    HsbcHkNames.TimeDepositColumns.DEPOSIT_NUMBER, depositNumber,
                    HsbcHkNames.TimeDepositColumns.CURRENCY, row.textAt(anchors.currency(), ANCHOR_TOLERANCE).orElse(""),
                    HsbcHkNames.TimeDepositColumns.PRINCIPAL,
                    row.textEndingAt(anchors.principal(), ANCHOR_TOLERANCE).orElse(""),
                    HsbcHkNames.TimeDepositColumns.INTEREST_RATE,
                    row.textEndingAt(anchors.interestRate(), ANCHOR_TOLERANCE).orElse(""),
                    HsbcHkNames.TimeDepositColumns.START_DATE,
                    row.textAt(anchors.date(), ANCHOR_TOLERANCE).orElse("").replaceFirst("/\\s*$", ""),
                    HsbcHkNames.TimeDepositColumns.MATURITY_DATE, maturityDate,
                    HsbcHkNames.TimeDepositColumns.MATURITY_TOTAL,
                    row.textEndingAt(anchors.maturityTotal(), ANCHOR_TOLERANCE).orElse("")));
        }
        TabularTable table = new TabularTableBuilder<>(HsbcHkNames.AccountSections.TIME_DEPOSITS,
                HsbcHkNames.TimeDepositColumns.ALL, depositRows,
                (row, column, index) -> new TabularCell(row.get(column))).buildTable();
        tables.add(new HsbcHkTransactionTable(table, pdf,
                HsbcHkTableLayouts.Type.TIME_DEPOSIT, statementDate));
    }

    /** Returns null when a merged box cannot be assigned to a declared numeric column. */
    private static List<PdfTextBox> splitForeignAmounts(List<PdfTextBox> boxes, PdfVisualRow header) {
        List<PdfTextBox> result = new ArrayList<>();
        float detailsX = header.leftOf(HsbcHkNames.TransactionColumns.DETAILS);
        for (PdfTextBox box : boxes) {
            if (Math.abs(box.left() - detailsX) > ANCHOR_TOLERANCE) {
                result.add(box);
                continue;
            }
            Matcher matcher = DETAILS_AND_AMOUNT.matcher(box.text().trim());
            if (!matcher.matches()) {
                result.add(box);
                continue;
            }
            String numericColumn = null;
            for (String candidate : List.of(HsbcHkNames.TransactionColumns.DEPOSIT,
                    HsbcHkNames.TransactionColumns.WITHDRAWAL,
                    HsbcHkNames.TransactionColumns.BALANCE)) {
                if (Math.abs(box.right() - header.rightOf(candidate)) <= ANCHOR_TOLERANCE) {
                    if (numericColumn != null) {
                        return null;
                    }
                    numericColumn = candidate;
                }
            }
            if (numericColumn == null) {
                return null;
            }
            result.add(new PdfTextBox(box.pageNumber(), matcher.group("details"),
                    box.left(), box.top(), box.left() + 65, box.bottom()));
            result.add(new PdfTextBox(box.pageNumber(), matcher.group("amount"),
                    box.right() - 35, box.top(), box.right(), box.bottom()));
        }
        return result;
    }

    private static Optional<LocalDate> statementDate(PdfLayoutDocument layout) {
        return layout.textBoxes().stream()
                .map(box -> STATEMENT_DATE.matcher(box.text()))
                .filter(Matcher::find)
                .map(matcher -> matcher.group())
                .map(value -> {
                    try {
                        return LocalDate.parse(value, FULL_DATE);
                    } catch (DateTimeParseException exception) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .findFirst();
    }

    private static int nextSectionIndex(List<PdfVisualRow> rows, int fromIndex) {
        for (int index = fromIndex; index < rows.size(); index++) {
            String text = rows.get(index).text();
            if (HsbcHkTableLayouts.Type.fromHeading(text) != null || text.startsWith("HKD Current")
                    || text.startsWith("Time Deposits")
                    || text.startsWith("Total Relationship Balance")) {
                return index;
            }
        }
        return rows.size();
    }

    private static Issue issue(HsbcHkIssueCode code, Pdf pdf, String key, String value) {
        return new Issue(code, IssueSeverity.ERROR, ISSUE_SOURCE,
                Map.of("fileName", pdf.getFileName(), key, value == null ? "unknown" : value));
    }

    private static boolean hasRequiredSavingsHeaders(HsbcHkTableLayouts.Type section, PdfVisualRow header) {
        List<String> required = new ArrayList<>(List.of(
                HsbcHkNames.TransactionColumns.DATE,
                HsbcHkNames.TransactionColumns.DETAILS,
                HsbcHkNames.TransactionColumns.DEPOSIT,
                HsbcHkNames.TransactionColumns.WITHDRAWAL,
                HsbcHkNames.TransactionColumns.BALANCE));
        if (section == HsbcHkTableLayouts.Type.FOREIGN_CURRENCY_SAVINGS) {
            required.add(HsbcHkNames.TransactionColumns.CURRENCY);
        }
        return required.stream().allMatch(header::hasText);
    }

    private static float currencyAnchor(PdfVisualRow header) {
        return header.leftOf(HsbcHkNames.TransactionColumns.CURRENCY);
    }

}
