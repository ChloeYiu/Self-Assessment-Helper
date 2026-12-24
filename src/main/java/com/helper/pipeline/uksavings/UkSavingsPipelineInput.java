package com.helper.pipeline.uksavings;

import com.helper.pipeline.TaxPipelineInput;
import java.util.Map;
import java.util.Objects;

/** Selected UK savings sources for one calculation run. */
public record UkSavingsPipelineInput(
        Map<UkSavingsSourceType, UkSavingsSourceInput> sourceInputs
) implements TaxPipelineInput {
    public UkSavingsPipelineInput {
        sourceInputs = Map.copyOf(Objects.requireNonNull(sourceInputs, "sourceInputs"));
    }
}
