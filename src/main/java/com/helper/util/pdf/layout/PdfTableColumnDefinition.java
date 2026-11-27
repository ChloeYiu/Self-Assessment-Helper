package com.helper.util.pdf.layout;

import java.util.Objects;

/** One column's fixed target position and body-value attachment edge. */
public record PdfTableColumnDefinition(String name, float targetX, PdfBodyAnchor bodyAnchor) {
    public PdfTableColumnDefinition {
        if (Objects.requireNonNull(name, "name").isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        Objects.requireNonNull(bodyAnchor, "bodyAnchor");
    }
}
