package com.helper.pipeline.uksavings;

import com.helper.config.TaxYear;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Combines selected UK savings source results for one requested tax year. */
public final class UkSavingsResultAssembler {
    /** Returns account evidence, total gross GBP interest, and source issues. */
    public UkSavingsPipelineResult assemble(
            TaxYear taxYear,
            List<UkSavingsSourceResult> sourceResults
    ) {
        Objects.requireNonNull(taxYear, "taxYear");
        BigDecimal total = BigDecimal.ZERO;
        List<UkSavingsAccountInterest> accountInterest = new ArrayList<>();
        List<Issue> issues = new ArrayList<>();
        for (UkSavingsSourceResult sourceResult : Objects.requireNonNull(sourceResults, "sourceResults")) {
            UkSavingsSourceResult source = Objects.requireNonNull(sourceResult, "sourceResult");
            issues.addAll(source.issues());
            if (!taxYear.equals(source.taxYear())) {
                issues.add(new Issue(
                        UkSavingsIssueCode.TAX_YEAR_MISMATCH,
                        IssueSeverity.ERROR,
                        "uk-savings-assembly",
                        Map.of("requestedTaxYear", Integer.toString(taxYear.getStartYear()),
                                "sourceTaxYear", Integer.toString(source.taxYear().getStartYear()))));
                continue;
            }
            if (source.issues().stream().anyMatch(issue -> issue.getSeverity() == IssueSeverity.ERROR)) {
                continue;
            }
            for (UkSavingsAccountInterest account : source.accountInterest()) {
                accountInterest.add(account);
                total = total.add(account.grossInterestGbp());
            }
        }
        return new UkSavingsPipelineResult(total, List.copyOf(accountInterest), List.copyOf(issues));
    }
}
