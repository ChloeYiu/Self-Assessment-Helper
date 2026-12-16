package com.helper.ingestion.transaction.hsbchk;

import com.helper.config.CurrencyCode;
import com.helper.pipeline.foreignbank.ForeignBankInterest;
import com.helper.util.table.TabularRow;
import com.helper.util.table.TabularTable;
import com.helper.util.table.TabularCell;
import com.helper.util.table.TabularTableBuilder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Normalized HSBC interest credits selected from savings transaction tables. */
public final class HsbcHkInterestTable {
    private final TabularTable table;

    public HsbcHkInterestTable(TabularTable table) {
        this.table = Objects.requireNonNull(table, "table");
    }

    public TabularTable getTable() {
        return table;
    }

    public static HsbcHkInterestTable fromCredits(List<ForeignBankInterest> credits) {
        TabularTable table = new TabularTableBuilder<>("HSBC HK Savings Interest",
                HsbcHkNames.SavingsInterestColumns.ALL, credits,
                HsbcHkInterestTable::interestCell).buildTable();
        return new HsbcHkInterestTable(table);
    }

    private static TabularCell interestCell(ForeignBankInterest interest, String column, int index) {
        return switch (column) {
            case HsbcHkNames.SavingsInterestColumns.CREDIT_DATE ->
                    new TabularCell(interest.creditDate().toString());
            case HsbcHkNames.SavingsInterestColumns.AMOUNT ->
                    new TabularCell(interest.amount().toPlainString());
            case HsbcHkNames.SavingsInterestColumns.CURRENCY_CODE ->
                    new TabularCell(interest.currencyCode().name());
            default -> throw new IllegalArgumentException("unsupported HSBC interest column: " + column);
        };
    }

    public List<ForeignBankInterest> getInterestCredits() {
        return table.getRows().stream().map(HsbcHkInterestTable::toInterestCredit).toList();
    }

    private static ForeignBankInterest toInterestCredit(TabularRow row) {
        return new ForeignBankInterest(
                LocalDate.parse(row.getText(HsbcHkNames.SavingsInterestColumns.CREDIT_DATE)),
                new BigDecimal(row.getText(HsbcHkNames.SavingsInterestColumns.AMOUNT)),
                CurrencyCode.parse(row.getText(HsbcHkNames.SavingsInterestColumns.CURRENCY_CODE),
                        "HSBC savings interest"));
    }
}
