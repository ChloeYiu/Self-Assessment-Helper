package com.helper.pipeline.foreignbank.citi;

import com.helper.ingestion.transaction.citi.CitiInterestTable;
import com.helper.issue.Issue;
import com.helper.pipeline.foreignbank.ForeignBankInterest;
import com.helper.pipeline.foreignbank.ForeignBankSourceResult;
import java.util.List;

/** Citi-specific imported savings facts and recoverable issues for one calculation run. */
public record CitiSourceResult(
        CitiInterestTable interestTable,
        List<Issue> issues
) implements ForeignBankSourceResult {
    /** Returns the Citi facts through the provider-neutral foreign-bank boundary. */
    @Override
    public List<ForeignBankInterest> interestCredits() {
        return interestTable.getInterestCredits();
    }
}
