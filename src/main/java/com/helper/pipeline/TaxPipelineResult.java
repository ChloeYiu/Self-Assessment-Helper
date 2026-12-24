package com.helper.pipeline;

import com.helper.income.implementation.capitalgain.CapitalGain;
import com.helper.income.implementation.dividend.Dividend;
import com.helper.income.implementation.savings.Saving;
import com.helper.issue.Issue;
import java.util.List;

/**
 * Prepared sources and non-fatal issues from one top-level tax pipeline.
 */
public interface TaxPipelineResult {
    default List<Dividend> ukDividendSources() {
        return List.of();
    }

    default List<Dividend> foreignDividendSources() {
        return List.of();
    }

    default List<Saving> ukSavingSources() {
        return List.of();
    }

    default List<Saving> foreignSavingSources() {
        return List.of();
    }

    default List<CapitalGain> capitalGainSources() {
        return List.of();
    }

    List<Issue> issues();
}
