package com.helper.pipeline.savings.citi;

import com.helper.ingestion.transaction.citi.CitiSavingsInterestTable;
import com.helper.issue.Issue;
import com.helper.pipeline.savings.SavingsSourceResult;
import java.util.List;

/** Citi-specific imported savings facts and recoverable issues for one calculation run. */
public record CitiSavingsSourceResult(
        CitiSavingsInterestTable savingsInterestTable,
        List<Issue> issues
) implements SavingsSourceResult {
}
