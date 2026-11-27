package com.helper.util.pdf.layout;

import java.util.List;
import java.util.Objects;

/**
 * Layout evidence extracted from one PDF as positioned text.
 */
public record PdfLayoutDocument(
        String sourceName,
        List<PdfTextBox> textBoxes
) {
    public PdfLayoutDocument {
        Objects.requireNonNull(sourceName, "sourceName");
        textBoxes = List.copyOf(Objects.requireNonNull(textBoxes, "textBoxes"));
    }
}
