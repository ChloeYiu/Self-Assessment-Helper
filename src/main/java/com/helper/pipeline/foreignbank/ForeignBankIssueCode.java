package com.helper.pipeline.foreignbank;

import com.helper.issue.IssueCode;

/** Recoverable conditions raised while preparing foreign-bank sources. */
public enum ForeignBankIssueCode implements IssueCode {
    FX_RATE_UNAVAILABLE("No usable HMRC FX rate was available for the foreign-bank currency."),
    SOURCE_NOT_REGISTERED("No foreign-bank source flow is registered for the selected source.");

    private final String debugReason;

    ForeignBankIssueCode(String debugReason) {
        this.debugReason = debugReason;
    }

    @Override
    public String getDebugReason() {
        return debugReason;
    }
}
