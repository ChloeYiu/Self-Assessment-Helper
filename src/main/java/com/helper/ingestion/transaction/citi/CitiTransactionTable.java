package com.helper.ingestion.transaction.citi;

import com.helper.util.pdf.Pdf;
import com.helper.util.table.TabularTable;
import java.util.Objects;

/** One complete Citi Transaction History table with its source PDF provenance. */
public final class CitiTransactionTable {
    private final TabularTable table;
    private final Pdf sourcePdf;
    private final String accountReference;

    /** Creates a Citi transaction table from the mapped generic table and its source PDF. */
    public CitiTransactionTable(TabularTable table, Pdf sourcePdf, String accountReference) {
        this.table = Objects.requireNonNull(table, "table");
        this.sourcePdf = Objects.requireNonNull(sourcePdf, "sourcePdf");
        this.accountReference = Objects.requireNonNull(accountReference, "accountReference");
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
}
