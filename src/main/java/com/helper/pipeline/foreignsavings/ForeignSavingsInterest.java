package com.helper.pipeline.foreignsavings;

import com.helper.config.CurrencyCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** One dated foreign-account interest credit before tax-year aggregation and FX conversion. */
public record ForeignSavingsInterest(
        LocalDate creditDate,
        BigDecimal amount,
        CurrencyCode currencyCode
) {
    public ForeignSavingsInterest {
        creditDate = Objects.requireNonNull(creditDate, "creditDate");
        amount = Objects.requireNonNull(amount, "amount");
        currencyCode = Objects.requireNonNull(currencyCode, "currencyCode");
    }
}
