package com.helper.pipeline.uksavings;

import com.helper.config.TaxYear;
import com.helper.issue.Issue;
import java.util.List;

/** Account-level annual interest and issues from one UK savings provider. */
public interface UkSavingsSourceResult {
    TaxYear taxYear();

    List<UkSavingsAccountInterest> accountInterest();

    List<Issue> issues();
}
