package com.helper.ingestion.transaction.citi;

import com.helper.config.CurrencyCode;
import com.helper.util.pdf.Pdf;
import com.helper.util.table.TabularTable;
import java.util.Objects;
import java.util.Optional;

/** One complete Citi Transaction History table with its source PDF provenance. */
public final class CitiTransactionTable {
    private final TabularTable table;
    private final Pdf sourcePdf;
    private final String accountReference;
    private final CurrencyCode currencyCode;

    /** Creates a Citi transaction table from the mapped generic table and its source PDF. */
    public CitiTransactionTable(
            TabularTable table,
            Pdf sourcePdf,
            String accountReference,
            CurrencyCode currencyCode
    ) {
        this.table = Objects.requireNonNull(table, "table");
        this.sourcePdf = Objects.requireNonNull(sourcePdf, "sourcePdf");
        this.accountReference = Objects.requireNonNull(accountReference, "accountReference");
        this.currencyCode = currencyCode;
    }

    /** Returns the complete mapped Transaction History table, including headings. */
    public TabularTable getTable() {
        return table;
    }

    /** Returns the PDF from which this table was mapped. */
    public Pdf getSourcePdf() {
        return sourcePdf;
    }

    /** Returns the Citi account reference printed above this Transaction Activities table. */
    public String getAccountReference() {
        return accountReference;
    }

    /** Returns the account currency when it is stated in the Citi account heading. */
    public Optional<CurrencyCode> getCurrencyCode() {
        return Optional.ofNullable(currencyCode);
    }
}
