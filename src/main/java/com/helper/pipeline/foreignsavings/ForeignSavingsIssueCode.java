package com.helper.pipeline.foreignsavings;

import com.helper.issue.IssueCode;

/** Recoverable conditions raised while preparing foreign-savings sources. */
public enum ForeignSavingsIssueCode implements IssueCode {
    FX_RATE_UNAVAILABLE("No usable HMRC FX rate was available for the foreign-savings currency."),
    SOURCE_NOT_REGISTERED("No foreign-savings source flow is registered for the selected source.");

    private final String debugReason;

    ForeignSavingsIssueCode(String debugReason) {
        this.debugReason = debugReason;
    }

    @Override
    public String getDebugReason() {
        return debugReason;
    }
}
