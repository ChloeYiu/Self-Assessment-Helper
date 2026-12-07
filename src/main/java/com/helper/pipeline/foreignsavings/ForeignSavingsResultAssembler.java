package com.helper.pipeline.foreignsavings;

import com.helper.config.TaxYear;
import com.helper.config.CurrencyCode;
import com.helper.income.implementation.savings.ForeignSaving;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.support.fx.FxRateExtractor;
import com.helper.support.registry.Registry;
import com.helper.support.registry.RegistryKeys;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Builds one foreign-savings result from provider-specific foreign-account facts. */
public final class ForeignSavingsResultAssembler {
    private static final String ISSUE_SOURCE = "foreign-savings-result-assembler";
    private final FxRateExtractor fxRateExtractor;

    /** Creates the assembler using the application's HMRC FX-table reader. */
    public ForeignSavingsResultAssembler() {
        this(new FxRateExtractor());
    }

    ForeignSavingsResultAssembler(FxRateExtractor fxRateExtractor) {
        this.fxRateExtractor = Objects.requireNonNull(fxRateExtractor, "fxRateExtractor");
    }

    /**
     * Builds tax-year foreign-savings sources from selected provider facts and run FX inputs.
     */
    public ForeignSavingsPipelineResult assemble(
            TaxYear taxYear,
            List<? extends ForeignSavingsSourceResult> sourceResults,
            Registry registry
    ) {
        Objects.requireNonNull(taxYear, "taxYear");
        Objects.requireNonNull(sourceResults, "sourceResults");
        Objects.requireNonNull(registry, "registry");

        Map<CurrencyCode, ForeignSaving> savingsByCurrency = new EnumMap<>(CurrencyCode.class);
        List<Issue> issues = new ArrayList<>();
        for (ForeignSavingsSourceResult sourceResult : sourceResults) {
            Objects.requireNonNull(sourceResult, "sourceResult");
            issues.addAll(sourceResult.issues());
            addInterestForTaxYear(taxYear, sourceResult.interestCredits(), savingsByCurrency);
        }

        List<ForeignSaving> savings = new ArrayList<>();
        for (ForeignSaving saving : savingsByCurrency.values()) {
            if (addFxRates(saving, registry, issues)) {
                savings.add(saving);
            }
        }
        return new ForeignSavingsPipelineResult(savings, issues);
    }

    private static void addInterestForTaxYear(
            TaxYear taxYear,
            List<ForeignSavingsInterest> interestCredits,
            Map<CurrencyCode, ForeignSaving> savingsByCurrency
    ) {
        for (ForeignSavingsInterest interest : Objects.requireNonNull(interestCredits, "interestCredits")) {
            if (!taxYear.contains(interest.creditDate())) {
                continue;
            }
            ForeignSaving saving = savingsByCurrency.computeIfAbsent(
                    interest.currencyCode(), currencyCode -> new ForeignSaving(taxYear, currencyCode));
            saving.addMonthlyIncome(taxYear.getPeriodForDate(interest.creditDate()), interest.amount());
        }
    }

    private boolean addFxRates(ForeignSaving saving, Registry registry, List<Issue> issues) {
        boolean hasMonthlyRate = addMonthlyFxRates(saving, registry);
        boolean hasYearlyRate = addYearlyFxRate(saving, registry);
        if (hasMonthlyRate || hasYearlyRate) {
            return true;
        }

        issues.add(new Issue(
                ForeignSavingsIssueCode.FX_RATE_UNAVAILABLE,
                IssueSeverity.ERROR,
                ISSUE_SOURCE,
                Map.of("currencyCode", saving.currencyCode.name())));
        return false;
    }

    private boolean addMonthlyFxRates(ForeignSaving saving, Registry registry) {
        try {
            saving.setMonthlyRates(fxRateExtractor.extractMonthlyRates(
                    registry.require(RegistryKeys.MONTHLY_FX_RATE_DOCUMENT), saving.currencyCode));
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private boolean addYearlyFxRate(ForeignSaving saving, Registry registry) {
        try {
            saving.setYearlyRate(fxRateExtractor.extractYearlyRate(
                    registry.require(RegistryKeys.YEARLY_FX_RATE_DOCUMENT), saving.currencyCode));
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

}
