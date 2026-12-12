package com.helper.util.pdf.layout;

import com.helper.util.table.TabularTable;
import java.util.Objects;
import java.util.Set;

/** A generic extracted table together with non-fatal layout conditions. */
public record PdfTableExtractionResult(TabularTable table, Set<PdfTableIssueCode> issueCodes) {
    public PdfTableExtractionResult {
        Objects.requireNonNull(table, "table");
        issueCodes = Set.copyOf(Objects.requireNonNull(issueCodes, "issueCodes"));
    }
}
