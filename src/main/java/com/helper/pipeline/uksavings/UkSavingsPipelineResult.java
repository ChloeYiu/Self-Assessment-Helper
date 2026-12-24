package com.helper.pipeline.uksavings;

import com.helper.issue.Issue;
import com.helper.income.implementation.savings.Saving;
import com.helper.pipeline.TaxPipelineResult;
import java.math.BigDecimal;
import java.util.List;

/** Annual reported UK savings interest and source issues. */
public record UkSavingsPipelineResult(
        BigDecimal grossInterestGbp,
        List<UkSavingsAccountInterest> accountInterest,
        List<Saving> ukSavingSources,
        List<Issue> issues
) implements TaxPipelineResult {
}
