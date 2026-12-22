package com.helper.pipeline.uksavings;

import com.helper.calculations.TaxCalculationRequest;
import com.helper.pipeline.TaxPipeline;
import com.helper.support.registry.Registry;
import java.io.IOException;

/** Coordinates selected UK savings sources and assembles their annual interest. */
public final class UkSavingsPipeline implements TaxPipeline {
    public UkSavingsPipeline(UkSavingsPipelineInput input, Registry registry) {
    }

    @Override
    public UkSavingsPipelineResult run(TaxCalculationRequest request)
            throws IOException, InterruptedException {
        throw new UnsupportedOperationException();
    }
}
