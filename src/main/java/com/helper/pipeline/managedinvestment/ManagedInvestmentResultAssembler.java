package com.helper.pipeline.managedinvestment;

import com.helper.config.TaxYear;
import com.helper.income.implementation.capitalgain.CapitalGain;
import com.helper.income.implementation.capitalgain.ManagedTradeCapitalGain;
import com.helper.income.implementation.dividend.Dividend;
import com.helper.income.implementation.dividend.ManagedTradeDividend;
import com.helper.income.implementation.savings.AnnualForeignSaving;
import com.helper.income.implementation.savings.LocalSaving;
import com.helper.income.implementation.savings.Saving;
import com.helper.issue.Issue;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Prepares income sources from provider-reported managed-investment amounts. */
public final class ManagedInvestmentResultAssembler {
    /**
     * Prepares one source per provider-reported income amount.
     *
     * @throws IllegalArgumentException if a source document states a different tax year
     */
    public ManagedInvestmentPipelineResult assemble(
            TaxYear taxYear,
            List<ManagedInvestmentSourceResult> sourceResults
    ) {
        Objects.requireNonNull(taxYear, "taxYear");
        List<Dividend> ukDividendSources = new ArrayList<>();
        List<Dividend> foreignDividendSources = new ArrayList<>();
        List<Saving> ukSavingSources = new ArrayList<>();
        List<Saving> foreignSavingSources = new ArrayList<>();
        List<CapitalGain> capitalGainSources = new ArrayList<>();
        List<Issue> issues = new ArrayList<>();

        for (ManagedInvestmentSourceResult sourceResult : Objects.requireNonNull(
                sourceResults, "sourceResults")) {
            Objects.requireNonNull(sourceResult, "sourceResult");
            if (!taxYear.equals(sourceResult.taxYear())) {
                throw new IllegalArgumentException(
                        "managed-investment source tax year must match calculation tax year");
            }
            sourceResult.reportedAmounts().forEach((incomeType, amount) -> {
                switch (incomeType) {
                    case UK_DIVIDENDS -> ukDividendSources.add(new ManagedTradeDividend(taxYear, amount));
                    case FOREIGN_DIVIDENDS -> foreignDividendSources.add(new ManagedTradeDividend(taxYear, amount));
                    case UK_SAVINGS -> ukSavingSources.add(new LocalSaving(taxYear, amount));
                    case FOREIGN_SAVINGS -> foreignSavingSources.add(new AnnualForeignSaving(taxYear, amount));
                    case CAPITAL_GAIN -> capitalGainSources.add(new ManagedTradeCapitalGain(taxYear, amount));
                    default -> throw new IllegalArgumentException(
                            "unsupported managed-investment income type: " + incomeType);
                }
            });
            issues.addAll(sourceResult.issues());
        }

        return new ManagedInvestmentPipelineResult(
                ukDividendSources,
                foreignDividendSources,
                ukSavingSources,
                foreignSavingSources,
                capitalGainSources,
                issues);
    }
}
