package com.helper.ingestion.transaction.hsbchk;

import com.helper.issue.IssueCode;

/** Recoverable HSBC Hong Kong statement-import conditions. */
public enum HsbcHkIssueCode implements IssueCode {
    STATEMENT_UNREADABLE("The selected HSBC Hong Kong statement could not be read."),
    TRANSACTION_TABLE_UNRECOGNIZED("An HSBC Hong Kong savings transaction table was not recognised."),
    TABLE_LAYOUT_UNRESOLVED("An HSBC Hong Kong savings transaction could not be mapped safely."),
    TIME_DEPOSIT_UNRESOLVED("An HSBC Hong Kong time deposit could not be mapped safely."),
    CONFLICTING_TIME_DEPOSIT("Selected HSBC Hong Kong statements disagree about one time deposit.");

    private final String debugReason;

    HsbcHkIssueCode(String debugReason) {
        this.debugReason = debugReason;
    }

    @Override
    public String getDebugReason() {
        return debugReason;
    }
}
