package com.helper.pipeline;

import static org.junit.Assert.assertEquals;

import com.helper.config.TaxYear;
import com.helper.income.IncomeType;
import com.helper.income.implementation.savings.LocalSaving;
import com.helper.income.implementation.dividend.Dividend;
import com.helper.income.implementation.dividend.model.DividendResult;
import com.helper.issue.Issue;
import com.helper.pipeline.selfdirectedinvestment.dividend.DividendIssueCode;
import com.helper.issue.IssueSeverity;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentPipelineResult;
import com.helper.pipeline.uksavings.UkSavingsAccountInterest;
import com.helper.pipeline.uksavings.UkSavingsPipelineResult;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class IncomeAssemblerTest {
    @Test
    public void add_investmentResultAddsDividendSourcesAndIssuesToTheTaxCalculationResult() {
        TaxYear taxYear = TaxYear.of(2025);
        Issue issue = new Issue(
                DividendIssueCode.UNIMPLEMENTED_METHOD,
                IssueSeverity.WARNING,
                "test",
                Map.of("isin", "IE00B44Z5B48"));
        IncomeAssembler assembler = new IncomeAssembler(taxYear);

        assembler.add(new SelfDirectedInvestmentPipelineResult(
                List.of(),
                List.of(new FixedDividend(taxYear, new BigDecimal("12.34"))),
                List.of(issue)));

        assertEquals(
                new BigDecimal("12.34"),
                assembler.build().findIncomeResult(IncomeType.FOREIGN_DIVIDENDS)
                        .orElseThrow().getGrossIncome());
        assertEquals(List.of(issue), assembler.build().getIssues());
    }

    @Test
    public void add_emptyResultContributesNoIncomeOrIssues() {
        IncomeAssembler assembler = new IncomeAssembler(TaxYear.of(2025));

        assembler.add(() -> List.of());

        assertEquals(BigDecimal.ZERO, assembler.build()
                .findIncomeResult(IncomeType.UK_SAVINGS).orElseThrow().getGrossIncome());
        assertEquals(List.of(), assembler.build().getIssues());
    }

    @Test
    public void add_ukSavingsResultAddsReportedGbpAmount() {
        TaxYear taxYear = TaxYear.of(2025);
        IncomeAssembler assembler = new IncomeAssembler(taxYear);
        LocalSaving saving = new LocalSaving(taxYear);
        saving.addAnnualIncome(new BigDecimal("12.34"));

        assembler.add(new UkSavingsPipelineResult(
                new BigDecimal("12.34"),
                List.of(new UkSavingsAccountInterest("123456-12345678", new BigDecimal("12.34"))),
                List.of(saving),
                List.of()));

        assertEquals(new BigDecimal("12.34"), assembler.build()
                .findIncomeResult(IncomeType.UK_SAVINGS).orElseThrow().getGrossIncome());
    }

    private record FixedDividend(TaxYear taxYear, BigDecimal amount) implements Dividend {
        @Override
        public DividendResult calculateDividendResult() {
            return new DividendResult(amount);
        }

        @Override
        public TaxYear getTaxYear() {
            return taxYear;
        }
    }
}
