package com.helper.util.pdf.layout;

import java.util.Objects;

/**
 * Text with its visible bounds on one PDF page.
 *
 * <p>Coordinates use PDFBox's direction-adjusted orientation: the top-left of the page is the
 * origin and values increase to the right and down the page.</p>
 */
public record PdfTextBox(
        int pageNumber,
        String text,
        float left,
        float top,
        float right,
        float bottom
) {
    public PdfTextBox {
        if (pageNumber < 1) {
            throw new IllegalArgumentException("pageNumber must be positive");
        }
        Objects.requireNonNull(text, "text");
        if (left > right || top > bottom) {
            throw new IllegalArgumentException("text box bounds must be ordered");
        }
    }
}
