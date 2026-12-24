package com.helper.pipeline.uksavings;

import com.helper.issue.Issue;
import com.helper.pipeline.TaxPipelineResult;
import java.math.BigDecimal;
import java.util.List;

/** Annual reported UK savings interest and source issues. */
public record UkSavingsPipelineResult(
        BigDecimal grossInterestGbp,
        List<UkSavingsAccountInterest> accountInterest,
        List<Issue> issues
) implements TaxPipelineResult {
}
