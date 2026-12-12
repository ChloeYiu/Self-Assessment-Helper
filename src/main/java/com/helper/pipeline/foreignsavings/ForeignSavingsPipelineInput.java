package com.helper.pipeline.foreignsavings;

import java.util.Map;
import java.util.Objects;

/**
 * Source-specific inputs selected for one foreign-savings pipeline run.
 *
 * <p>Each source input keeps document, API, and other acquisition details inside its provider
 * boundary.</p>
 */
public final class ForeignSavingsPipelineInput {
    private final Map<ForeignSavingsSource, ForeignSavingsSourceInput> sourceInputs;

    /** Creates foreign-savings pipeline input from source-specific selected inputs. */
    public ForeignSavingsPipelineInput(
            Map<ForeignSavingsSource, ForeignSavingsSourceInput> sourceInputs
    ) {
        this.sourceInputs = Map.copyOf(Objects.requireNonNull(sourceInputs, "sourceInputs"));
        if (sourceInputs.isEmpty()) {
            throw new IllegalArgumentException("sourceInputs must not be empty");
        }
    }

    /** Returns selected opaque inputs keyed by foreign-savings source. */
    public Map<ForeignSavingsSource, ForeignSavingsSourceInput> getSourceInputs() {
        return sourceInputs;
    }
}
