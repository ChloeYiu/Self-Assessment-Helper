package com.helper.income.implementation.savings;

import com.helper.config.CurrencyCode;
import com.helper.config.TaxYear;
import com.helper.config.TaxYearPeriod;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class MonthlyForeignSavingTest {

    @Test
    public void calculateSavingAmount_prefersYearlyWhenItProducesLowerGbp() {
        MonthlyForeignSaving income = new MonthlyForeignSaving(TaxYear.of(2025), CurrencyCode.HKD);

        income.addMonthlyIncome(TaxYearPeriod.MAY, new BigDecimal("1000"));
        income.addMonthlyIncome(TaxYearPeriod.JUNE, new BigDecimal("1000"));

        income.setMonthlyRates(Map.of(
            TaxYearPeriod.MAY, new BigDecimal("10"),
            TaxYearPeriod.JUNE, new BigDecimal("10")
        ));
        income.setYearlyRate(new BigDecimal("12"));

        BigDecimal monthly = income.calculateSavingAmountWithMonthlyRates();
        BigDecimal yearly = income.calculateSavingAmountWithYearlyRate();
        BigDecimal selected = income.calculateSavingAmount();

        assertBigDecimalEquals("200.00", monthly);
        assertBigDecimalEquals("166.67", yearly);
        assertBigDecimalEquals("166.67", selected);
        assertEquals(ForeignSavingsCalculationMethod.YEARLY_AVERAGE, income.getCalculationMethod());
    }

    @Test
    public void calculateSavingAmount_prefersMonthlyWhenItProducesLowerGbp() {
        MonthlyForeignSaving income = new MonthlyForeignSaving(TaxYear.of(2025), CurrencyCode.HKD);

        income.addMonthlyIncome(TaxYearPeriod.MAY, new BigDecimal("1000"));
        income.addMonthlyIncome(TaxYearPeriod.JUNE, new BigDecimal("1000"));

        income.setMonthlyRates(Map.of(
            TaxYearPeriod.MAY, new BigDecimal("12"),
            TaxYearPeriod.JUNE, new BigDecimal("12")
        ));
        income.setYearlyRate(new BigDecimal("10"));

        BigDecimal monthly = income.calculateSavingAmountWithMonthlyRates();
        BigDecimal yearly = income.calculateSavingAmountWithYearlyRate();
        BigDecimal selected = income.calculateSavingAmount();

        assertBigDecimalEquals("166.66", monthly);
        assertBigDecimalEquals("200.00", yearly);
        assertBigDecimalEquals("166.66", selected);
        assertEquals(ForeignSavingsCalculationMethod.MONTHLY, income.getCalculationMethod());
    }

    @Test
    public void calculateSavingAmount_usesMonthlyWhenOnlyMonthlyRatesExist() {
        MonthlyForeignSaving income = new MonthlyForeignSaving(TaxYear.of(2025), CurrencyCode.HKD);

        income.addMonthlyIncome(TaxYearPeriod.MAY, new BigDecimal("1000"));
        income.setMonthlyRates(Map.of(TaxYearPeriod.MAY, new BigDecimal("10")));

        assertBigDecimalEquals("100.00", income.calculateSavingAmount());
        assertEquals(ForeignSavingsCalculationMethod.MONTHLY, income.getCalculationMethod());
    }

    @Test
    public void calculateSavingAmount_usesYearlyWhenOnlyYearlyRateExists() {
        MonthlyForeignSaving income = new MonthlyForeignSaving(TaxYear.of(2025), CurrencyCode.HKD);

        income.addMonthlyIncome(TaxYearPeriod.MAY, new BigDecimal("1000"));
        income.setYearlyRate(new BigDecimal("10"));

        assertBigDecimalEquals("100.00", income.calculateSavingAmount());
        assertEquals(ForeignSavingsCalculationMethod.YEARLY_AVERAGE, income.getCalculationMethod());
    }

    @Test(expected = IllegalStateException.class)
    public void calculateSavingAmount_throwsWhenIncomeExistsWithoutAnyRate() {
        MonthlyForeignSaving income = new MonthlyForeignSaving(TaxYear.of(2025), CurrencyCode.HKD);

        income.addMonthlyIncome(TaxYearPeriod.MAY, new BigDecimal("1000"));

        income.calculateSavingAmount();
    }

    @Test
    public void calculateSavingAmountWithMonthlyRates_supportsThirteenTaxYearPeriods() {
        MonthlyForeignSaving income = new MonthlyForeignSaving(TaxYear.of(2025), CurrencyCode.HKD);

        Map<TaxYearPeriod, BigDecimal> monthlyRates = new EnumMap<>(TaxYearPeriod.class);
        for (TaxYearPeriod period : TaxYearPeriod.values()) {
            income.addMonthlyIncome(period, new BigDecimal("100"));
            monthlyRates.put(period, new BigDecimal("10"));
        }
        income.setMonthlyRates(monthlyRates);

        BigDecimal monthly = income.calculateSavingAmountWithMonthlyRates();

        assertBigDecimalEquals("130.00", monthly);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsWhenCurrencyCodeIsNull() {
        new MonthlyForeignSaving(TaxYear.of(2025), null);
    }

    @Test(expected = NullPointerException.class)
    public void setMonthlyRates_throwsWhenRateIsNull() {
        MonthlyForeignSaving income = new MonthlyForeignSaving(TaxYear.of(2025), CurrencyCode.HKD);
        Map<TaxYearPeriod, BigDecimal> monthlyRates = new EnumMap<>(TaxYearPeriod.class);
        monthlyRates.put(TaxYearPeriod.MAY, null);

        income.setMonthlyRates(monthlyRates);
    }

    @Test
    public void calculateSavingAmount_accumulatesIncomeForSameMonth() {
        MonthlyForeignSaving income = new MonthlyForeignSaving(TaxYear.of(2025), CurrencyCode.HKD);

        income.addMonthlyIncome(TaxYearPeriod.MAY, new BigDecimal("1000"));
        income.addMonthlyIncome(TaxYearPeriod.MAY, new BigDecimal("500"));
        income.setMonthlyRates(Map.of(TaxYearPeriod.MAY, new BigDecimal("10")));

        assertBigDecimalEquals("150.00", income.calculateSavingAmount());
    }

    private static void assertBigDecimalEquals(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
