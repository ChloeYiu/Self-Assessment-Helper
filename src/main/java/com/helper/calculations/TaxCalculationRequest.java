package com.helper.calculations;

import com.helper.config.TaxYear;
import com.helper.pipeline.TaxPipelineInput;
import com.helper.pipeline.TaxPipelineType;
import java.util.Map;
import java.util.Objects;

/** User-supplied tax year and selected top-level pipeline inputs for one calculation run. */
public record TaxCalculationRequest(
        TaxYear taxYear,
        Map<TaxPipelineType, TaxPipelineInput> pipelineInputs
) {
    public TaxCalculationRequest {
        taxYear = Objects.requireNonNull(taxYear, "taxYear");
        pipelineInputs = Map.copyOf(Objects.requireNonNull(pipelineInputs, "pipelineInputs"));
        if (pipelineInputs.isEmpty()) {
            throw new IllegalArgumentException("pipelineInputs must not be empty");
        }
    }
}
