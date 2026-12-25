package com.helper.pipeline.managedinvestment;

import com.helper.issue.Issue;
import com.helper.pipeline.TaxPipelineResult;
import com.helper.income.implementation.capitalgain.CapitalGain;
import com.helper.income.implementation.dividend.Dividend;
import com.helper.income.implementation.savings.Saving;
import java.util.List;
import java.util.Objects;

/**
 * Prepared managed-investment sources and recoverable issues for one calculation run.
 */
public record ManagedInvestmentPipelineResult(
        List<Dividend> ukDividendSources,
        List<Dividend> foreignDividendSources,
        List<Saving> ukSavingSources,
        List<Saving> foreignSavingSources,
        List<CapitalGain> capitalGainSources,
        List<Issue> issues
) implements TaxPipelineResult {
    public ManagedInvestmentPipelineResult {
        ukDividendSources = List.copyOf(Objects.requireNonNull(
                ukDividendSources, "ukDividendSources"));
        foreignDividendSources = List.copyOf(Objects.requireNonNull(
                foreignDividendSources, "foreignDividendSources"));
        ukSavingSources = List.copyOf(Objects.requireNonNull(
                ukSavingSources, "ukSavingSources"));
        foreignSavingSources = List.copyOf(Objects.requireNonNull(
                foreignSavingSources, "foreignSavingSources"));
        capitalGainSources = List.copyOf(Objects.requireNonNull(
                capitalGainSources, "capitalGainSources"));
        issues = List.copyOf(Objects.requireNonNull(issues, "issues"));
    }
}
