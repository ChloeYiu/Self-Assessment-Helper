package com.helper.ingestion.taxstatement.cahoot;

import com.helper.issue.IssueCode;

/** Recoverable problems in a Cahoot annual account summary. */
public enum CahootIssueCode implements IssueCode {
    GROSS_INTEREST_UNAVAILABLE("The account row has no readable gross-interest amount."),
    ACCOUNT_REFERENCE_UNAVAILABLE("The account row has no readable account reference."),
    ACCOUNT_ROWS_UNAVAILABLE("The summary has no readable account rows.");

    private final String debugReason;

    CahootIssueCode(String debugReason) {
        this.debugReason = debugReason;
    }

    @Override
    public String getDebugReason() {
        return debugReason;
    }
}
