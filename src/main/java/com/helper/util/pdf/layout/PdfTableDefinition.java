package com.helper.util.pdf.layout;

import java.util.List;
import java.util.Objects;

/**
 * Provider-supplied table layout rules for one table occurrence.
 *
 * <p>The provider selects the table region and supplies one target x position for every output
 * column. Targets may be fixed for a statement format or derived from that format's headers before
 * this definition is created.</p>
 */
public record PdfTableDefinition(
        String name,
        Region region,
        List<PdfTableColumnDefinition> columns,
        float anchorTolerance,
        float rowTolerance
) {
    public PdfTableDefinition {
        if (Objects.requireNonNull(name, "name").isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        Objects.requireNonNull(region, "region");
        columns = List.copyOf(Objects.requireNonNull(columns, "columns"));
        if (columns.isEmpty()) {
            throw new IllegalArgumentException("columns must not be empty");
        }
        if (anchorTolerance < 0 || rowTolerance < 0) {
            throw new IllegalArgumentException("table tolerances must not be negative");
        }
    }

    /** Selected vertical areas of a table, using direction-adjusted PDF coordinates. */
    public record Region(List<PageBounds> pageBounds) {
        public Region {
            pageBounds = List.copyOf(Objects.requireNonNull(pageBounds, "pageBounds"));
            if (pageBounds.isEmpty()) throw new IllegalArgumentException("pageBounds must not be empty");
        }

        public Region(int pageNumber, float top, float bottom) {
            this(List.of(new PageBounds(pageNumber, top, bottom)));
        }

        /** Returns whether a text box is fully inside one selected page area. */
        public boolean contains(PdfTextBox textBox) {
            return pageBounds.stream().anyMatch(bounds -> bounds.contains(textBox));
        }

        /** One selected vertical area on one PDF page. */
        public record PageBounds(int pageNumber, float top, float bottom) {
            public PageBounds {
                if (pageNumber < 1) throw new IllegalArgumentException("pageNumber must be positive");
                if (top > bottom) throw new IllegalArgumentException("table region bounds must be ordered");
            }

            private boolean contains(PdfTextBox textBox) {
                return textBox.pageNumber() == pageNumber
                        && textBox.top() >= top
                        && textBox.bottom() <= bottom;
            }
        }
    }
}
