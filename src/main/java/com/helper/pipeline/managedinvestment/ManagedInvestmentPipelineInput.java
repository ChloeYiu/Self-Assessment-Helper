package com.helper.pipeline.managedinvestment;

import java.util.Map;
import java.util.Objects;

/**
 * Selected managed-investment source inputs for one calculation run.
 *
 * <p>Each provider-specific input keeps its document, API, or other acquisition details inside
 * that source's boundary.</p>
 */
public final class ManagedInvestmentPipelineInput {
    private final Map<ManagedInvestmentSource, ManagedInvestmentSourceInput> sourceInputs;

    /** Creates a run input from source-specific selected inputs. */
    public ManagedInvestmentPipelineInput(
            Map<ManagedInvestmentSource, ManagedInvestmentSourceInput> sourceInputs
    ) {
        this.sourceInputs = Map.copyOf(Objects.requireNonNull(sourceInputs, "sourceInputs"));
        if (sourceInputs.isEmpty()) {
            throw new IllegalArgumentException("sourceInputs must not be empty");
        }
    }

    /** Returns selected opaque inputs keyed by managed-investment source. */
    public Map<ManagedInvestmentSource, ManagedInvestmentSourceInput> getSourceInputs() {
        return sourceInputs;
    }
}
