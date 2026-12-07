package com.helper.pipeline.foreignsavings;

import com.helper.issue.Issue;
import java.util.List;

/** Provider-neutral foreign-account facts and recoverable issues from one source. */
public interface ForeignSavingsSourceResult {
    /** Returns dated foreign-account interest credits before tax-year aggregation. */
    List<ForeignSavingsInterest> interestCredits();

    /** Returns recoverable issues raised while importing the provider source. */
    List<Issue> issues();
}
