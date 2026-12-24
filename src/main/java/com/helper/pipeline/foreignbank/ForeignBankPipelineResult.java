package com.helper.pipeline.foreignbank;

import com.helper.income.implementation.savings.Saving;
import com.helper.issue.Issue;
import com.helper.pipeline.TaxPipelineResult;
import java.util.List;

/** Prepared foreign-bank sources and recoverable issues for one calculation run. */
public record ForeignBankPipelineResult(
        List<Saving> foreignSavingSources,
        List<Issue> issues
) implements TaxPipelineResult {
}
