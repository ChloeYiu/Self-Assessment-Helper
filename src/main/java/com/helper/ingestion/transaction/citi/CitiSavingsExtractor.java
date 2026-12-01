package com.helper.ingestion.transaction.citi;

import com.helper.config.CurrencyCode;
import com.helper.util.table.TabularCell;
import com.helper.util.table.TabularRow;
import com.helper.util.table.TabularTable;
import com.helper.util.table.TabularTableBuilder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Selects and normalizes savings-interest rows from Citi Transaction History tables. */
public final class CitiSavingsExtractor {
    private static final DateTimeFormatter CITI_DATE_FORMATTER = DateTimeFormatter.ofPattern("MM/dd/uu");
    private static final Pattern INTEREST_WORD = Pattern.compile("\\bInterest\\b");
    private static final Pattern FIXED_DEPOSIT_TRANSFER = Pattern.compile(".*RGPL(?<depositNumber>\\d+).*");

    /**
     * Will select Interest Booster and time-deposit savings rows from recognised transaction
     * tables.
     */
    public CitiSavingsInterestTable extract(List<CitiTransactionTable> transactionTables) {
        List<CitiTransactionTable> tables = List.copyOf(Objects.requireNonNull(
                transactionTables, "transactionTables"));
        Map<String, LocalDate> fixedDepositCreditDates = findFixedDepositCreditDates(tables);
        List<InterestRow> interestRows = new ArrayList<>();
        for (CitiTransactionTable transactionTable : tables) {
            addInterestBoosterRows(transactionTable, interestRows);
            addFixedDepositRows(transactionTable, fixedDepositCreditDates, interestRows);
        }

        TabularTable table = new TabularTableBuilder<>(
                CitiNames.Tables.SAVINGS_INTEREST,
                CitiNames.SavingsInterestColumns.ALL,
                interestRows,
                CitiSavingsExtractor::createInterestCell)
                .buildTable();
        return new CitiSavingsInterestTable(table);
    }

    private static void addInterestBoosterRows(
            CitiTransactionTable transactionTable,
            List<InterestRow> interestRows
    ) {
        TabularTable table = Objects.requireNonNull(transactionTable, "transactionTable").getTable();
        if (!CitiNames.Tables.INTEREST_BOOSTER.equals(table.getName().orElse(null))) {
            return;
        }

        for (TabularRow row : table.getRows()) {
            String description = row.getText(CitiNames.InterestBoosterColumns.DESCRIPTION);
            if (!isInterestBoosterCredit(description)) {
                continue;
            }
            interestRows.add(new InterestRow(
                    LocalDate.parse(
                            row.getText(CitiNames.InterestBoosterColumns.TRANSACTION_DATE),
                            CITI_DATE_FORMATTER),
                    parseAmount(row.getText(CitiNames.InterestBoosterColumns.DEPOSIT)),
                    transactionTable.getCurrencyCode().orElseThrow(() -> new IllegalArgumentException(
                            "Citi Interest Booster table has no account currency")),
                    CitiSavingsInterestTable.InterestType.INTEREST_BOOSTER));
        }
    }

    private static boolean isInterestBoosterCredit(String description) {
        return INTEREST_WORD.matcher(description).find();
    }

    private static void addFixedDepositRows(
            CitiTransactionTable transactionTable,
            Map<String, LocalDate> fixedDepositCreditDates,
            List<InterestRow> interestRows
    ) {
        TabularTable table = Objects.requireNonNull(transactionTable, "transactionTable").getTable();
        if (!CitiNames.Tables.TIME_DEPOSIT.equals(table.getName().orElse(null))) {
            return;
        }

        for (TabularRow row : table.getRows()) {
            if (!isFixedDepositInterestRow(row)) {
                continue;
            }
            LocalDate creditDate = fixedDepositCreditDates.get(
                    row.getText(CitiNames.TimeDepositColumns.DEPOSIT_NUMBER));
            if (creditDate == null) {
                continue;
            }
            interestRows.add(new InterestRow(
                    creditDate,
                    parseAmount(row.getText(CitiNames.TimeDepositColumns.INTEREST)),
                    CurrencyCode.parse(row.getText(CitiNames.TimeDepositColumns.CURRENCY), "Citi Time Deposit"),
                    CitiSavingsInterestTable.InterestType.FIXED_DEPOSIT));
        }
    }

    private static boolean isFixedDepositInterestRow(TabularRow row) {
        String remarks = row.getText(CitiNames.TimeDepositColumns.REMARKS);
        return remarks.contains("Redemption") || remarks.contains("Maturity");
    }

    private static Map<String, LocalDate> findFixedDepositCreditDates(
            List<CitiTransactionTable> transactionTables
    ) {
        return transactionTables.stream()
                .map(CitiTransactionTable::getTable)
                .filter(table -> CitiNames.Tables.INTEREST_BOOSTER.equals(table.getName().orElse(null)))
                .flatMap(table -> table.getRows().stream())
                .map(CitiSavingsExtractor::fixedDepositCreditDate)
                .flatMap(Optional::stream)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (firstDate, ignoredDuplicateDate) -> firstDate));
    }

    private static Optional<Map.Entry<String, LocalDate>> fixedDepositCreditDate(TabularRow row) {
        Matcher matcher = FIXED_DEPOSIT_TRANSFER.matcher(
                row.getText(CitiNames.InterestBoosterColumns.DESCRIPTION));
        if (!matcher.matches()) {
            return Optional.empty();
        }
        LocalDate creditDate = LocalDate.parse(
                row.getText(CitiNames.InterestBoosterColumns.TRANSACTION_DATE),
                CITI_DATE_FORMATTER);
        return Optional.of(Map.entry(matcher.group("depositNumber"), creditDate));
    }

    private static BigDecimal parseAmount(String amount) {
        return new BigDecimal(amount.replace(",", "").replace(" ", ""));
    }

    private static TabularCell createInterestCell(InterestRow row, String columnName, int rowIndex) {
        return switch (columnName) {
            case CitiNames.SavingsInterestColumns.CREDIT_DATE -> new TabularCell(row.creditDate().toString());
            case CitiNames.SavingsInterestColumns.AMOUNT -> new TabularCell(row.amount().toPlainString());
            case CitiNames.SavingsInterestColumns.CURRENCY_CODE -> new TabularCell(row.currencyCode().name());
            case CitiNames.SavingsInterestColumns.INTEREST_TYPE -> new TabularCell(row.interestType().name());
            default -> throw new IllegalArgumentException("unsupported Citi savings interest column: " + columnName);
        };
    }

    private record InterestRow(
            LocalDate creditDate,
            BigDecimal amount,
            CurrencyCode currencyCode,
            CitiSavingsInterestTable.InterestType interestType
    ) {
    }
}
