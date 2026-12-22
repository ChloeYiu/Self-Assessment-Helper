package com.helper.pipeline.uksavings;

import com.helper.pipeline.TaxPipelineInput;
import java.util.Map;

/** Selected UK savings sources for one calculation run. */
public record UkSavingsPipelineInput(
        Map<UkSavingsSourceType, UkSavingsSourceInput> sourceInputs
) implements TaxPipelineInput {
}
