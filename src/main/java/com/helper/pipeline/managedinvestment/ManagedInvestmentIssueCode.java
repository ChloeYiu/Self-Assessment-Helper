package com.helper.pipeline.managedinvestment;

import com.helper.issue.IssueCode;

/** Recoverable conditions raised while preparing managed-investment sources. */
public enum ManagedInvestmentIssueCode implements IssueCode {
    SOURCE_NOT_REGISTERED("No managed-investment source flow is registered for the selected source.");

    private final String debugReason;

    ManagedInvestmentIssueCode(String debugReason) {
        this.debugReason = debugReason;
    }

    @Override
    public String getDebugReason() {
        return debugReason;
    }
}
