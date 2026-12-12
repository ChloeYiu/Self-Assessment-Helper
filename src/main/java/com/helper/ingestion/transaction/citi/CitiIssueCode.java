package com.helper.ingestion.transaction.citi;

import com.helper.issue.IssueCode;

/** Recoverable Citi statement-import conditions. */
public enum CitiIssueCode implements IssueCode {
    STATEMENT_UNREADABLE("The selected Citi statement could not be read."),
    TRANSACTION_TABLE_UNRECOGNIZED("A Citi Transaction Activities table was not recognised."),
    TABLE_LAYOUT_UNRESOLVED("A Citi table value could not be assigned to one declared column.");

    private final String debugReason;

    CitiIssueCode(String debugReason) {
        this.debugReason = debugReason;
    }

    @Override
    public String getDebugReason() {
        return debugReason;
    }
}
