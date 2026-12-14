package com.helper.ingestion.transaction.citi;

import com.helper.config.CurrencyCode;
import com.helper.pipeline.foreignbank.ForeignBankInterest;
import com.helper.util.table.TabularRow;
import com.helper.util.table.TabularTable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Normalized Citi bank-interest rows selected from one or more transaction tables. */
public final class CitiInterestTable {
    /** Identifies the supported Citi product that paid the interest. */
    public enum InterestType {
        INTEREST_BOOSTER,
        FIXED_DEPOSIT
    }

    private final TabularTable table;

    /** Creates a normalized table of Citi bank-interest rows. */
    public CitiInterestTable(TabularTable table) {
        this.table = Objects.requireNonNull(table, "table");
    }

    /** Returns the normalized bank-interest table. */
    public TabularTable getTable() {
        return table;
    }

    /** Returns the provider-neutral interest facts used by the foreign-bank pipeline. */
    public List<ForeignBankInterest> getInterestCredits() {
        return table.getRows().stream()
                .map(CitiInterestTable::toInterestCredit)
                .toList();
    }

    private static ForeignBankInterest toInterestCredit(TabularRow row) {
        return new ForeignBankInterest(
                LocalDate.parse(row.getText(CitiNames.SavingsInterestColumns.CREDIT_DATE)),
                new BigDecimal(row.getText(CitiNames.SavingsInterestColumns.AMOUNT)),
                CurrencyCode.parse(
                        row.getText(CitiNames.SavingsInterestColumns.CURRENCY_CODE),
                        "Citi savings interest"));
    }
}
