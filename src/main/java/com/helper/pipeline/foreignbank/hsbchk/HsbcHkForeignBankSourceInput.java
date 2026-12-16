package com.helper.pipeline.foreignbank.hsbchk;

import com.helper.pipeline.foreignbank.ForeignBankSourceInput;
import com.helper.util.pdf.Pdf;
import java.util.List;
import java.util.Objects;

/** Selected HSBC Hong Kong statement PDFs for one foreign-bank calculation run. */
public record HsbcHkForeignBankSourceInput(List<Pdf> pdfs) implements ForeignBankSourceInput {
    public HsbcHkForeignBankSourceInput {
        pdfs = List.copyOf(Objects.requireNonNull(pdfs, "pdfs"));
        if (pdfs.isEmpty()) {
            throw new IllegalArgumentException("pdfs must not be empty");
        }
    }
}
