package com.helper.pipeline.foreignbank;

import com.helper.pipeline.TaxPipelineInput;
import java.util.Map;
import java.util.Objects;

/**
 * Source-specific inputs selected for one foreign-bank pipeline run.
 *
 * <p>Each source input keeps document, API, and other acquisition details inside its provider
 * boundary.</p>
 */
public record ForeignBankPipelineInput(
        Map<ForeignBankSourceType, ForeignBankSourceInput> sourceInputs
) implements TaxPipelineInput {
    /** Creates foreign-bank pipeline input from source-specific selected inputs. */
    public ForeignBankPipelineInput {
        sourceInputs = Map.copyOf(Objects.requireNonNull(sourceInputs, "sourceInputs"));
    }

    /** Returns selected opaque inputs keyed by foreign-bank source. */
    public Map<ForeignBankSourceType, ForeignBankSourceInput> getSourceInputs() {
        return sourceInputs;
    }
}
