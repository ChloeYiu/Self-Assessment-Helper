package com.helper.pipeline.managedinvestment;

import com.helper.pipeline.TaxPipelineInput;
import java.util.Map;
import java.util.Objects;

/**
 * Selected managed-investment source inputs for one calculation run.
 *
 * <p>Each provider-specific input keeps its document, API, or other acquisition details inside
 * that source's boundary.</p>
 */
public record ManagedInvestmentPipelineInput(
        Map<ManagedInvestmentSourceType, ManagedInvestmentSourceInput> sourceInputs
) implements TaxPipelineInput {
    /** Creates a run input from source-specific selected inputs. */
    public ManagedInvestmentPipelineInput {
        sourceInputs = Map.copyOf(Objects.requireNonNull(sourceInputs, "sourceInputs"));
    }

    /** Returns selected opaque inputs keyed by managed-investment source. */
    public Map<ManagedInvestmentSourceType, ManagedInvestmentSourceInput> getSourceInputs() {
        return sourceInputs;
    }
}
