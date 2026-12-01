package com.helper.pipeline.savings;

import com.helper.income.implementation.savings.ForeignSaving;
import com.helper.issue.Issue;
import com.helper.pipeline.TaxPipelineResult;
import java.util.List;

/** Prepared foreign-savings sources and recoverable issues for one calculation run. */
public record SavingsPipelineResult(
        List<ForeignSaving> foreignSavingSources,
        List<Issue> issues
) implements TaxPipelineResult {
}
