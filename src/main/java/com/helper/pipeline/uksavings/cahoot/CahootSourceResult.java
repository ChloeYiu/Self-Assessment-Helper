package com.helper.pipeline.uksavings.cahoot;

import com.helper.config.TaxYear;
import com.helper.issue.Issue;
import com.helper.pipeline.uksavings.UkSavingsAccountInterest;
import com.helper.pipeline.uksavings.UkSavingsSourceResult;
import java.util.List;

/** Cahoot's annual account-interest facts and recoverable issues. */
public record CahootSourceResult(
        TaxYear taxYear,
        List<UkSavingsAccountInterest> accountInterest,
        List<Issue> issues
) implements UkSavingsSourceResult {
}
