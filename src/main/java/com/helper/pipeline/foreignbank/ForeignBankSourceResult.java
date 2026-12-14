package com.helper.pipeline.foreignbank;

import com.helper.issue.Issue;
import java.util.List;

/** Provider-neutral foreign-account facts and recoverable issues from one source. */
public interface ForeignBankSourceResult {
    /** Returns dated foreign-account interest credits before tax-year aggregation. */
    List<ForeignBankInterest> interestCredits();

    /** Returns recoverable issues raised while importing the provider source. */
    List<Issue> issues();
}
