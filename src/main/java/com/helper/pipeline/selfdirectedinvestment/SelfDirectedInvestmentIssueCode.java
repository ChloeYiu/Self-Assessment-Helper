package com.helper.pipeline.selfdirectedinvestment;

import com.helper.issue.IssueCode;

/** Recoverable conditions raised while preparing self-directed investment sources. */
public enum SelfDirectedInvestmentIssueCode implements IssueCode {
    SOURCE_NOT_REGISTERED("No self-directed investment source flow is registered for the selected source.");

    private final String debugReason;

    SelfDirectedInvestmentIssueCode(String debugReason) {
        this.debugReason = debugReason;
    }

    @Override
    public String getDebugReason() {
        return debugReason;
    }
}
