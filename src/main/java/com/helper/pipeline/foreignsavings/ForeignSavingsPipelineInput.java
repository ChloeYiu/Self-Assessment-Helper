package com.helper.pipeline.foreignsavings;

import com.helper.util.pdf.Pdf;
import java.util.List;
import java.util.Objects;

/**
 * Adapter-supplied source PDFs selected for one foreign-savings pipeline run.
 *
 * <p>The core pipeline receives PDFs only; paths, uploads, and other acquisition details stay
 * above this boundary.</p>
 */
public final class ForeignSavingsPipelineInput {
    private final List<Pdf> pdfs;

    /** Creates foreign-savings pipeline input from adapter-created PDF values. */
    public ForeignSavingsPipelineInput(List<Pdf> pdfs) {
        this.pdfs = List.copyOf(Objects.requireNonNull(pdfs, "pdfs"));
        if (pdfs.isEmpty()) {
            throw new IllegalArgumentException("pdfs must not be empty");
        }
    }

    /** Returns the selected source PDFs. */
    public List<Pdf> getPdfs() {
        return pdfs;
    }
}
