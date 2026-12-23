package com.helper.pipeline.uksavings.cahoot;

import com.helper.pipeline.uksavings.UkSavingsSourceInput;
import com.helper.util.pdf.Pdf;
import java.util.Objects;

/** One selected Cahoot annual account summary. */
public record CahootSourceInput(Pdf pdf) implements UkSavingsSourceInput {
    public CahootSourceInput {
        Objects.requireNonNull(pdf, "pdf");
    }
}
