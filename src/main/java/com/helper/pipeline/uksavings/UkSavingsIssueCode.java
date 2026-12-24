package com.helper.pipeline.uksavings;

import com.helper.issue.IssueCode;

/** Problems found while selecting or assembling UK savings sources. */
public enum UkSavingsIssueCode implements IssueCode {
    SOURCE_NOT_REGISTERED("No UK savings source flow is registered for the selected provider."),
    TAX_YEAR_MISMATCH("The source summary states a different tax year.");

    private final String debugReason;

    UkSavingsIssueCode(String debugReason) {
        this.debugReason = debugReason;
    }

    @Override
    public String getDebugReason() {
        return debugReason;
    }
}
