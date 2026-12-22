package com.helper.pipeline.uksavings;

import com.helper.config.TaxYear;
import java.util.List;

/** Combines selected UK savings source results for one requested tax year. */
public final class UkSavingsResultAssembler {
    /** Returns account evidence, total gross GBP interest, and source issues. */
    public UkSavingsPipelineResult assemble(
            TaxYear taxYear,
            List<UkSavingsSourceResult> sourceResults
    ) {
        throw new UnsupportedOperationException();
    }
}
