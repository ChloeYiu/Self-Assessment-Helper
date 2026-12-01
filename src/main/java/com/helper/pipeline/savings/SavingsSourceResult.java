package com.helper.pipeline.savings;

import com.helper.issue.Issue;
import java.util.List;

/** Provider-neutral recoverable issues from one savings source. */
public interface SavingsSourceResult {
    /** Returns recoverable issues raised while importing the provider source. */
    List<Issue> issues();
}
