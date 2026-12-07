package com.helper.pipeline.foreignsavings.citi;

import com.helper.ingestion.transaction.citi.CitiSavingsInterestTable;
import com.helper.issue.Issue;
import com.helper.pipeline.foreignsavings.ForeignSavingsInterest;
import com.helper.pipeline.foreignsavings.ForeignSavingsSourceResult;
import java.util.List;

/** Citi-specific imported savings facts and recoverable issues for one calculation run. */
public record CitiForeignSavingsSourceResult(
        CitiSavingsInterestTable savingsInterestTable,
        List<Issue> issues
) implements ForeignSavingsSourceResult {
    /** Returns the Citi facts through the provider-neutral foreign-savings boundary. */
    @Override
    public List<ForeignSavingsInterest> interestCredits() {
        return savingsInterestTable.getInterestCredits();
    }
}
