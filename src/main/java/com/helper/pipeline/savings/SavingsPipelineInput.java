package com.helper.pipeline.savings;

import com.helper.util.pdf.Pdf;
import java.util.List;

/**
 * Adapter-supplied source PDFs selected for one savings-pipeline run.
 *
 * <p>The core pipeline receives PDFs only; paths, uploads, and other acquisition details stay
 * above this boundary.</p>
 */
public final class SavingsPipelineInput {
    /** Creates savings-pipeline input from adapter-created PDF values. */
    public SavingsPipelineInput(List<Pdf> pdfs) {
        throw new UnsupportedOperationException();
    }

    /** Returns the selected source PDFs. */
    public List<Pdf> getPdfs() {
        throw new UnsupportedOperationException();
    }
}
