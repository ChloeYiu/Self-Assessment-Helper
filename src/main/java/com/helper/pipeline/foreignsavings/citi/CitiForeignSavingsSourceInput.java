package com.helper.pipeline.foreignsavings.citi;

import com.helper.pipeline.foreignsavings.ForeignSavingsSourceInput;
import com.helper.util.pdf.Pdf;
import java.util.List;
import java.util.Objects;

/** Selected Citi statement PDFs for one foreign-savings calculation run. */
public final class CitiForeignSavingsSourceInput implements ForeignSavingsSourceInput {
    private final List<Pdf> pdfs;

    /** Creates a Citi source input from selected statement PDFs. */
    public CitiForeignSavingsSourceInput(List<Pdf> pdfs) {
        this.pdfs = List.copyOf(Objects.requireNonNull(pdfs, "pdfs"));
        if (pdfs.isEmpty()) {
            throw new IllegalArgumentException("pdfs must not be empty");
        }
    }

    /** Returns the selected Citi statement PDFs. */
    public List<Pdf> getPdfs() {
        return pdfs;
    }
}
