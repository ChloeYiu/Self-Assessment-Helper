package com.helper.pipeline.managedinvestment.jpmpi;


import com.helper.pipeline.managedinvestment.ManagedInvestmentSourceInput;
import com.helper.util.pdf.Pdf;
import java.util.List;
import java.util.Objects;

/** Selected JPMPI annual tax-pack PDFs for one managed-investment calculation run. */
public record JpmpiSourceInput(List<Pdf> pdfs) implements ManagedInvestmentSourceInput {
    /** Creates a JPMPI source input from the selected annual tax-pack PDFs. */
    public JpmpiSourceInput {
        pdfs = List.copyOf(Objects.requireNonNull(pdfs, "pdfs"));
        if (pdfs.isEmpty()) {
            throw new IllegalArgumentException("pdfs must not be empty");
        }
    }

    /** Returns the selected annual tax-pack PDFs. */
    public List<Pdf> getPdfs() {
        return pdfs;
    }
}
