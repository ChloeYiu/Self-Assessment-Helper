package com.helper.ingestion.transaction.hsbchk;

import com.helper.issue.Issue;
import java.util.List;

/** HSBC tables and recoverable mapping issues from one statement PDF. */
public record HsbcHkStatementMappingResult(
        List<HsbcHkTransactionTable> transactionTables,
        List<Issue> issues
) {
    public HsbcHkStatementMappingResult {
        transactionTables = List.copyOf(transactionTables);
        issues = List.copyOf(issues);
    }
}
