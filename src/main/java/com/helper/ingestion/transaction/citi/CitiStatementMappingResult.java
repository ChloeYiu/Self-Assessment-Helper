package com.helper.ingestion.transaction.citi;

import com.helper.issue.Issue;
import java.util.List;

/** Accepted Citi Transaction Activities tables and recoverable mapping issues from one PDF. */
public record CitiStatementMappingResult(
        List<CitiTransactionTable> transactionTables,
        List<Issue> issues
) {
    public CitiStatementMappingResult {
        transactionTables = List.copyOf(transactionTables);
        issues = List.copyOf(issues);
    }
}
