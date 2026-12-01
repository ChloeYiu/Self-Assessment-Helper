package com.helper.ingestion.transaction.citi;

import com.helper.util.table.TabularTable;
import java.util.Objects;

/** Normalized Citi savings-interest rows selected from one or more transaction tables. */
public final class CitiSavingsInterestTable {
    /** Identifies the supported Citi product that paid the interest. */
    public enum InterestType {
        INTEREST_BOOSTER,
        FIXED_DEPOSIT
    }

    private final TabularTable table;

    /** Creates a normalized table of Citi savings-interest rows. */
    public CitiSavingsInterestTable(TabularTable table) {
        this.table = Objects.requireNonNull(table, "table");
    }

    /** Returns the normalized savings-interest table. */
    public TabularTable getTable() {
        return table;
    }
}
