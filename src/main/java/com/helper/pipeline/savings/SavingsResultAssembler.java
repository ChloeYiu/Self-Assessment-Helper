package com.helper.pipeline.savings;

import com.helper.config.TaxYear;
import com.helper.support.registry.Registry;
import java.util.List;

/** Builds one savings-pipeline result from provider-specific savings source results. */
public final class SavingsResultAssembler {
    /**
     * Will apply tax-year selection, cross-source validation, and run FX inputs to savings
     * source results.
     */
    public SavingsPipelineResult assemble(
            TaxYear taxYear,
            List<SavingsSourceResult> sourceResults,
            Registry registry
    ) {
        throw new UnsupportedOperationException();
    }
}
