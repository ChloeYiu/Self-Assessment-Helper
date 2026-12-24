package com.helper.income;

import com.helper.config.TaxYear;
import java.math.BigDecimal;

/**
 * Base interface for all income sources
 */
public interface Income {
    /**
     * Adds an already-final GBP amount that is ready to use for tax.
     *
     * <p>The amount bypasses source-specific calculation because an upstream pipeline has
     * already prepared the GBP income figure.</p>
     */
    void addTaxReadyAmount(BigDecimal amountGbp);

    /**
     * Get the income type
     */
    IncomeType getIncomeType();

    /**
     * Calculate this income and any side-products together
     */
    IncomeResult calculateResult();

    /**
     * Get the tax year this income applies to
     */
    TaxYear getTaxYear();
}
