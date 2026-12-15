package com.helper.pipeline.foreignbank.citi;


import com.helper.pipeline.foreignbank.ForeignBankSourceInput;
import com.helper.util.pdf.Pdf;
import java.util.List;
import java.util.Objects;

/** Selected Citi statement PDFs for one foreign-bank calculation run. */
public record CitiForeignBankSourceInput(List<Pdf> pdfs) implements ForeignBankSourceInput {
    /** Creates a Citi source input from selected statement PDFs. */
    public CitiForeignBankSourceInput {
        pdfs = List.copyOf(Objects.requireNonNull(pdfs, "pdfs"));
        if (pdfs.isEmpty()) {
            throw new IllegalArgumentException("pdfs must not be empty");
        }
    }

    /** Returns the selected Citi statement PDFs. */
    public List<Pdf> getPdfs() {
        return pdfs;
    }
}
