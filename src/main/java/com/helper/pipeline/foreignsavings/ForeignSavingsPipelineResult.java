package com.helper.pipeline.foreignsavings;

import com.helper.income.implementation.savings.ForeignSaving;
import com.helper.issue.Issue;
import com.helper.pipeline.TaxPipelineResult;
import java.util.List;

/** Prepared foreign-savings sources and recoverable issues for one calculation run. */
public record ForeignSavingsPipelineResult(
        List<ForeignSaving> foreignSavingSources,
        List<Issue> issues
) implements TaxPipelineResult {
}
