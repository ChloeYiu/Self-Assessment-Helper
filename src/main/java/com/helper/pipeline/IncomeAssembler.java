package com.helper.pipeline;

import com.helper.calculations.TaxCalculationResult;
import com.helper.config.TaxYear;
import com.helper.income.IncomeResult;
import com.helper.income.Income;
import com.helper.income.IncomeType;
import com.helper.income.implementation.ForeignDividendIncome;
import com.helper.income.implementation.ForeignSavingsIncome;
import com.helper.income.implementation.CapitalGainIncome;
import com.helper.income.implementation.UkDividendIncome;
import com.helper.income.implementation.UkSavingsIncome;
import com.helper.issue.Issue;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Builds the income aggregates for one tax calculation from pipeline results.
 */
public final class IncomeAssembler {
    private final UkDividendIncome ukDividendIncome;
    private final ForeignDividendIncome foreignDividendIncome;
    private final UkSavingsIncome ukSavingIncome;
    private final ForeignSavingsIncome foreignSavingIncome;
    private final CapitalGainIncome capitalGainIncome;
    private final Map<IncomeType, Income> incomesByType;
    private final List<Issue> issues = new ArrayList<>();

    /** Creates an assembler and its tax-year-specific income aggregates. */
    public IncomeAssembler(TaxYear taxYear) {
        Objects.requireNonNull(taxYear, "taxYear");
        this.ukDividendIncome = new UkDividendIncome(taxYear);
        this.foreignDividendIncome = new ForeignDividendIncome(taxYear);
        this.ukSavingIncome = new UkSavingsIncome(taxYear);
        this.foreignSavingIncome = new ForeignSavingsIncome(taxYear);
        this.capitalGainIncome = new CapitalGainIncome(taxYear);
        this.incomesByType = new EnumMap<>(IncomeType.class);
        List.of(ukDividendIncome, foreignDividendIncome, ukSavingIncome, foreignSavingIncome, capitalGainIncome)
                .forEach(income -> incomesByType.put(income.getIncomeType(), income));
    }

    /** Adds each prepared source to its matching income aggregate. */
    public void add(TaxPipelineResult result) {
        Objects.requireNonNull(result, "result");
        result.ukDividendSources().forEach(ukDividendIncome::addSource);
        result.foreignDividendSources().forEach(foreignDividendIncome::addSource);
        result.ukSavingSources().forEach(ukSavingIncome::addSource);
        result.foreignSavingSources().forEach(foreignSavingIncome::addSource);
        result.capitalGainSources().forEach(capitalGainIncome::addSource);
        issues.addAll(result.issues());
    }

    /** Returns the one completed tax-calculation result assembled so far. */
    public TaxCalculationResult build() {
        Map<IncomeType, IncomeResult> incomeResults = new EnumMap<>(IncomeType.class);
        incomesByType.forEach((incomeType, income) -> incomeResults.put(incomeType, income.calculateResult()));
        return new TaxCalculationResult(ukDividendIncome.getTaxYear(), incomeResults, issues);
    }
}
