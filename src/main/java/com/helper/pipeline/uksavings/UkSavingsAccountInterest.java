package com.helper.pipeline.uksavings;

import java.math.BigDecimal;

/** Gross interest printed for one account in an annual UK savings summary. */
public record UkSavingsAccountInterest(
        String accountReference,
        BigDecimal grossInterestGbp
) {
}
