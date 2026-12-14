package com.helper.pipeline.foreignsavings;

import com.helper.pipeline.TaxPipelineInput;
import java.util.Map;
import java.util.Objects;

/**
 * Source-specific inputs selected for one foreign-savings pipeline run.
 *
 * <p>Each source input keeps document, API, and other acquisition details inside its provider
 * boundary.</p>
 */
public record ForeignSavingsPipelineInput(
        Map<ForeignSavingsSource, ForeignSavingsSourceInput> sourceInputs
) implements TaxPipelineInput {
    /** Creates foreign-savings pipeline input from source-specific selected inputs. */
    public ForeignSavingsPipelineInput {
        sourceInputs = Map.copyOf(Objects.requireNonNull(sourceInputs, "sourceInputs"));
    }

    /** Returns selected opaque inputs keyed by foreign-savings source. */
    public Map<ForeignSavingsSource, ForeignSavingsSourceInput> getSourceInputs() {
        return sourceInputs;
    }
}
