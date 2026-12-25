package com.helper.income.implementation.savings;

import com.helper.config.CurrencyCode;
import com.helper.config.TaxYear;
import com.helper.config.TaxYearPeriod;
import com.helper.income.implementation.ForeignSavingsIncome;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AnnualForeignSavingTest {

    @Test
    public void calculateSavingAmount_returnsReportedGbpWithoutFxConversion() {
        TaxYear taxYear = TaxYear.of(2025);
        AnnualForeignSaving saving = new AnnualForeignSaving(taxYear, new BigDecimal("12.34"));

        assertEquals(new BigDecimal("12.34"), saving.calculateSavingAmount());
        assertEquals(taxYear, saving.getTaxYear());
    }

    @Test
    public void foreignSavingsIncome_sumsAnnualAndMonthlySources() {
        TaxYear taxYear = TaxYear.of(2025);
        MonthlyForeignSaving monthlySaving = new MonthlyForeignSaving(taxYear, CurrencyCode.HKD);
        monthlySaving.addMonthlyIncome(TaxYearPeriod.MAY, new BigDecimal("100.00"));
        monthlySaving.setMonthlyRates(Map.of(TaxYearPeriod.MAY, new BigDecimal("10")));

        ForeignSavingsIncome income = new ForeignSavingsIncome(taxYear);
        income.addSource(new AnnualForeignSaving(taxYear, new BigDecimal("12.34")));
        income.addSource(monthlySaving);

        assertEquals(new BigDecimal("22.34"), income.calculateResult().getGrossIncome());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_rejectsNullGbpAmount() {
        new AnnualForeignSaving(TaxYear.of(2025), null);
    }
}
