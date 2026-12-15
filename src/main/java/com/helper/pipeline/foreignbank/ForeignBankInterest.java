package com.helper.pipeline.foreignbank;

import com.helper.config.CurrencyCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** One dated foreign-account interest credit before tax-year aggregation and FX conversion. */
public record ForeignBankInterest(
        LocalDate creditDate,
        BigDecimal amount,
        CurrencyCode currencyCode
) {
    public ForeignBankInterest {
        creditDate = Objects.requireNonNull(creditDate, "creditDate");
        amount = Objects.requireNonNull(amount, "amount");
        currencyCode = Objects.requireNonNull(currencyCode, "currencyCode");
    }
}
