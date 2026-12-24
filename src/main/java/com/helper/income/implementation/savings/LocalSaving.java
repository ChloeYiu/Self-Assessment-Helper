package com.helper.income.implementation.savings;

import com.helper.config.TaxYear;
import com.helper.config.TaxYearPeriod;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Models UK savings income already denominated in GBP.
 */
public class LocalSaving implements Saving {

    public TaxYear taxYear;
    private final Map<TaxYearPeriod, BigDecimal> monthlyIncome;
    private BigDecimal annualIncome;

    public LocalSaving(TaxYear taxYear) {
        this(taxYear, BigDecimal.ZERO);
    }

    /** Creates a source from one provider-reported annual GBP total. */
    public LocalSaving(TaxYear taxYear, BigDecimal annualIncome) {
        this.taxYear = Objects.requireNonNull(taxYear, "taxYear");
        this.monthlyIncome = new EnumMap<>(TaxYearPeriod.class);
        this.annualIncome = Objects.requireNonNull(annualIncome, "annualIncome");
    }

    @Override
    public BigDecimal calculateSavingAmount() {
        BigDecimal monthlyTotal = monthlyIncome.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return monthlyTotal.add(annualIncome);
    }

    @Override
    public TaxYear getTaxYear() {
        return taxYear;
    }

    public void addMonthlyIncome(TaxYearPeriod period, BigDecimal amount) {
        monthlyIncome.merge(
            Objects.requireNonNull(period, "period"),
            Objects.requireNonNull(amount, "amount"),
            BigDecimal::add
        );
    }

    /** Adds provider-reported annual GBP interest. */
    public void addAnnualIncome(BigDecimal amountGbp) {
        annualIncome = annualIncome.add(Objects.requireNonNull(amountGbp, "amountGbp"));
    }
}
