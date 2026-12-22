package com.helper.pipeline.uksavings.cahoot;

import com.helper.pipeline.uksavings.UkSavingsSourceInput;
import com.helper.util.pdf.Pdf;

/** One selected Cahoot annual account summary. */
public record CahootSourceInput(Pdf pdf) implements UkSavingsSourceInput {
}
