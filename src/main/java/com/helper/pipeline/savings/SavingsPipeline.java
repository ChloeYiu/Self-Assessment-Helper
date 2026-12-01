package com.helper.pipeline.savings;

import com.helper.calculations.TaxCalculationRequest;
import com.helper.pipeline.TaxPipeline;
import com.helper.support.registry.Registry;
import java.io.IOException;

/** Coordinates selected savings-source importers and the savings result assembler. */
public final class SavingsPipeline implements TaxPipeline {
    /** Creates the registry-bound savings pipeline. */
    public SavingsPipeline(Registry registry) {
        throw new UnsupportedOperationException();
    }

    /** Runs the configured savings-source import and result assembly steps. */
    @Override
    public SavingsPipelineResult run(TaxCalculationRequest request)
            throws IOException, InterruptedException {
        throw new UnsupportedOperationException();
    }
}
