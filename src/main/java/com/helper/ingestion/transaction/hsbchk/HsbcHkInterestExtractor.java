package com.helper.ingestion.transaction.hsbchk;

import com.helper.config.CurrencyCode;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.pipeline.foreignbank.ForeignBankInterest;
import com.helper.util.table.TabularRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Selects dated CREDIT INTEREST deposits from mapped HSBC savings tables. */
public final class HsbcHkInterestExtractor {
    private static final String ISSUE_SOURCE = "hsbc-hk-interest-extractor";
    private static final DateTimeFormatter TRANSACTION_DATE =
            DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH);

    /** Returns interest facts and issues without applying tax-year or FX rules. */
    public ExtractionResult extract(List<HsbcHkTransactionTable> transactionTables) {
        Objects.requireNonNull(transactionTables, "transactionTables");
        List<ForeignBankInterest> interests = new ArrayList<>();
        List<Issue> issues = new ArrayList<>();
        for (HsbcHkTransactionTable mappedTable : transactionTables) {
            if (mappedTable.type() == HsbcHkTableLayouts.Type.TIME_DEPOSIT) {
                continue;
            }
            for (TabularRow row : mappedTable.table().getRows()) {
                String details = row.getCell(HsbcHkNames.TransactionColumns.DETAILS)
                        .flatMap(cell -> cell.getNormalizedText()).orElse("").trim();
                if (!HsbcHkNames.CREDIT_INTEREST.equals(details)) {
                    continue;
                }
                try {
                    LocalDate date = parseCreditDate(
                            row.getText(HsbcHkNames.TransactionColumns.DATE), mappedTable.statementDate());
                    BigDecimal amount = new BigDecimal(
                            row.getText(HsbcHkNames.TransactionColumns.DEPOSIT).replace(",", ""));
                    if (amount.signum() <= 0) {
                        throw new IllegalArgumentException("interest deposit must be positive");
                    }
                    CurrencyCode currency = mappedTable.type() == HsbcHkTableLayouts.Type.HKD_SAVINGS
                            ? CurrencyCode.HKD
                            : CurrencyCode.parse(row.getText(HsbcHkNames.TransactionColumns.CURRENCY),
                                    "HSBC foreign savings");
                    interests.add(new ForeignBankInterest(date, amount, currency));
                } catch (IllegalArgumentException exception) {
                    issues.add(new Issue(HsbcHkIssueCode.TABLE_LAYOUT_UNRESOLVED, IssueSeverity.ERROR,
                            ISSUE_SOURCE, Map.of("statementDate", mappedTable.statementDate().toString(),
                                    "section", mappedTable.type().name(),
                                    "reason", exception.getMessage())));
                }
            }
        }
        return new ExtractionResult(HsbcHkInterestTable.fromCredits(interests), issues);
    }

    private static LocalDate parseCreditDate(String dayAndMonth, LocalDate statementDate) {
        LocalDate date;
        try {
            date = LocalDate.parse(dayAndMonth + " " + statementDate.getYear(), TRANSACTION_DATE);
            if (date.getMonthValue() > statementDate.getMonthValue()) {
                date = date.minusYears(1);
            }
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("invalid interest credit date: " + dayAndMonth, exception);
        }
        if (date.isAfter(statementDate)) {
            throw new IllegalArgumentException("interest credit is after statement date");
        }
        return date;
    }

    /** Extracted provider-neutral facts and row-level issues. */
    public record ExtractionResult(HsbcHkInterestTable interestTable, List<Issue> issues) {
        public ExtractionResult {
            Objects.requireNonNull(interestTable, "interestTable");
            issues = List.copyOf(issues);
        }
    }
}
