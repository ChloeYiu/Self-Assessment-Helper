package com.helper.pipeline.foreignbank;

import com.helper.config.TaxYear;
import com.helper.config.CurrencyCode;
import com.helper.income.implementation.savings.MonthlyForeignSaving;
import com.helper.income.implementation.savings.Saving;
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

/** Builds foreign-saving outputs from provider-specific foreign-bank facts. */
public final class ForeignBankResultAssembler {
    private static final String ISSUE_SOURCE = "foreign-bank-result-assembler";
    private final FxRateExtractor fxRateExtractor;

    /** Creates the assembler using the application's HMRC FX-table reader. */
    public ForeignBankResultAssembler() {
        this(new FxRateExtractor());
    }

    ForeignBankResultAssembler(FxRateExtractor fxRateExtractor) {
        this.fxRateExtractor = Objects.requireNonNull(fxRateExtractor, "fxRateExtractor");
    }

    /**
     * Builds tax-year foreign-bank sources from selected provider facts and run FX inputs.
     */
    public ForeignBankPipelineResult assemble(
            TaxYear taxYear,
            List<? extends ForeignBankSourceResult> sourceResults,
            Registry registry
    ) {
        Objects.requireNonNull(taxYear, "taxYear");
        Objects.requireNonNull(sourceResults, "sourceResults");
        Objects.requireNonNull(registry, "registry");

        Map<CurrencyCode, MonthlyForeignSaving> savingsByCurrency = new EnumMap<>(CurrencyCode.class);
        List<Issue> issues = new ArrayList<>();
        for (ForeignBankSourceResult sourceResult : sourceResults) {
            Objects.requireNonNull(sourceResult, "sourceResult");
            issues.addAll(sourceResult.issues());
            addInterestForTaxYear(taxYear, sourceResult.interestCredits(), savingsByCurrency);
        }

        List<Saving> savings = new ArrayList<>();
        for (MonthlyForeignSaving saving : savingsByCurrency.values()) {
            if (addFxRates(saving, registry, issues)) {
                savings.add(saving);
            }
        }
        return new ForeignBankPipelineResult(savings, issues);
    }

    private static void addInterestForTaxYear(
            TaxYear taxYear,
            List<ForeignBankInterest> interestCredits,
            Map<CurrencyCode, MonthlyForeignSaving> savingsByCurrency
    ) {
        for (ForeignBankInterest interest : Objects.requireNonNull(interestCredits, "interestCredits")) {
            if (!taxYear.contains(interest.creditDate())) {
                continue;
            }
            MonthlyForeignSaving saving = savingsByCurrency.computeIfAbsent(
                    interest.currencyCode(), currencyCode -> new MonthlyForeignSaving(taxYear, currencyCode));
            saving.addMonthlyIncome(taxYear.getPeriodForDate(interest.creditDate()), interest.amount());
        }
    }

    private boolean addFxRates(MonthlyForeignSaving saving, Registry registry, List<Issue> issues) {
        boolean hasMonthlyRate = addMonthlyFxRates(saving, registry);
        boolean hasYearlyRate = addYearlyFxRate(saving, registry);
        if (hasMonthlyRate || hasYearlyRate) {
            return true;
        }

        issues.add(new Issue(
                ForeignBankIssueCode.FX_RATE_UNAVAILABLE,
                IssueSeverity.ERROR,
                ISSUE_SOURCE,
                Map.of("currencyCode", saving.currencyCode.name())));
        return false;
    }

    private boolean addMonthlyFxRates(MonthlyForeignSaving saving, Registry registry) {
        try {
            saving.setMonthlyRates(fxRateExtractor.extractMonthlyRates(
                    registry.require(RegistryKeys.MONTHLY_FX_RATE_DOCUMENT), saving.currencyCode));
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private boolean addYearlyFxRate(MonthlyForeignSaving saving, Registry registry) {
        try {
            saving.setYearlyRate(fxRateExtractor.extractYearlyRate(
                    registry.require(RegistryKeys.YEARLY_FX_RATE_DOCUMENT), saving.currencyCode));
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

}
