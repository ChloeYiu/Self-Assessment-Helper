package com.helper.pipeline.uksavings;

import static org.junit.Assert.assertEquals;

import com.helper.config.TaxYear;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.pipeline.uksavings.cahoot.CahootSourceResult;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class UkSavingsResultAssemblerTest {
    @Test
    public void assemble_excludesWrongYearAndErroredSummariesWhileKeepingTheirIssues() {
        Issue unreadableInterest = new Issue(
                com.helper.ingestion.taxstatement.cahoot.CahootIssueCode.GROSS_INTEREST_UNAVAILABLE,
                IssueSeverity.ERROR,
                "cahoot-summary",
                Map.of("lineIndex", "1"));
        UkSavingsPipelineResult result = new UkSavingsResultAssembler().assemble(TaxYear.of(2025), List.of(
                source(2025, "12.34", List.of()),
                source(2024, "90.00", List.of()),
                source(2025, "50.00", List.of(unreadableInterest))));

        assertEquals(new BigDecimal("12.34"), result.grossInterestGbp());
        assertEquals(1, result.accountInterest().size());
        assertEquals(2, result.issues().size());
        assertEquals(UkSavingsIssueCode.TAX_YEAR_MISMATCH, result.issues().get(0).getCode());
        assertEquals(unreadableInterest, result.issues().get(1));
    }

    private static CahootSourceResult source(int startYear, String amount, List<Issue> issues) {
        return new CahootSourceResult(
                TaxYear.of(startYear),
                List.of(new UkSavingsAccountInterest("123456-12345678", new BigDecimal(amount))),
                issues);
    }
}
