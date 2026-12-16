package com.helper.ingestion.transaction.hsbchk;

import com.helper.util.pdf.Pdf;
import com.helper.util.table.TabularTable;
import java.time.LocalDate;
import java.util.Objects;

/** One mapped HSBC account table with its statement context. */
public record HsbcHkTransactionTable(
        TabularTable table,
        Pdf sourcePdf,
        HsbcHkTableLayouts.Type type,
        LocalDate statementDate
) {
    public HsbcHkTransactionTable {
        Objects.requireNonNull(table, "table");
        Objects.requireNonNull(sourcePdf, "sourcePdf");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(statementDate, "statementDate");
    }
}
