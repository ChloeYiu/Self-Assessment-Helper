package com.helper.income.implementation.savings;

import com.helper.config.TaxYear;
import java.math.BigDecimal;
import java.util.Objects;

/** Foreign savings amount reported by a provider as a tax-year GBP total. */
public record AnnualForeignSaving(TaxYear taxYear, BigDecimal amountGbp) implements Saving {
    public AnnualForeignSaving {
        Objects.requireNonNull(taxYear, "taxYear");
        Objects.requireNonNull(amountGbp, "amountGbp");
    }

    @Override
    public BigDecimal calculateSavingAmount() {
        return amountGbp;
    }

    @Override
    public TaxYear getTaxYear() {
        return taxYear;
    }
}
