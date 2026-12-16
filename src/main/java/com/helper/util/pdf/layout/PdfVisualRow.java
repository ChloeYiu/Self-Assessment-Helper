package com.helper.util.pdf.layout;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Text boxes that share a visual line on one PDF page. */
public final class PdfVisualRow {
    private final List<PdfTextBox> boxes = new ArrayList<>();

    private PdfVisualRow(PdfTextBox first) {
        boxes.add(first);
    }

    public static List<PdfVisualRow> group(PdfLayoutDocument layout, float rowTolerance) {
        List<PdfVisualRow> rows = new ArrayList<>();
        for (PdfTextBox box : layout.textBoxes().stream()
                .sorted(Comparator.comparing(PdfTextBox::pageNumber)
                        .thenComparing(PdfTextBox::top).thenComparing(PdfTextBox::left)).toList()) {
            if (rows.isEmpty() || !rows.get(rows.size() - 1).sameLine(box, rowTolerance)) {
                rows.add(new PdfVisualRow(box));
            } else {
                rows.get(rows.size() - 1).boxes.add(box);
            }
        }
        return rows;
    }

    private boolean sameLine(PdfTextBox box, float rowTolerance) {
        return pageNumber() == box.pageNumber() && Math.abs(top() - box.top()) <= rowTolerance;
    }

    public int pageNumber() {
        return boxes.get(0).pageNumber();
    }

    public float top() {
        return boxes.stream().map(PdfTextBox::top).min(Float::compare).orElseThrow();
    }

    public float bottom() {
        return boxes.stream().map(PdfTextBox::bottom).max(Float::compare).orElseThrow();
    }

    public List<PdfTextBox> boxes() {
        return List.copyOf(boxes);
    }

    public String text() {
        return boxes.stream().sorted(Comparator.comparing(PdfTextBox::left))
                .map(PdfTextBox::text).collect(Collectors.joining(" ")).trim();
    }

    public boolean hasText(String text) {
        return boxes.stream().anyMatch(box -> box.text().trim().equals(text));
    }

    public float leftOf(String text) {
        return boxes.stream().filter(box -> box.text().trim().equals(text))
                .map(PdfTextBox::left).findFirst().orElseThrow();
    }

    public float rightOf(String text) {
        return boxes.stream().filter(box -> box.text().trim().equals(text))
                .map(PdfTextBox::right).findFirst().orElseThrow();
    }

    public boolean hasBoxAt(float x, float anchorTolerance) {
        return boxes.stream().anyMatch(box -> Math.abs(box.left() - x) <= anchorTolerance);
    }

    public Optional<String> textAt(float x, float anchorTolerance) {
        return boxes.stream().filter(box -> Math.abs(box.left() - x) <= anchorTolerance)
                .map(PdfTextBox::text).map(String::trim).findFirst();
    }

    public Optional<String> textEndingAt(float x, float anchorTolerance) {
        return boxes.stream().filter(box -> Math.abs(box.right() - x) <= anchorTolerance)
                .map(PdfTextBox::text).map(String::trim).findFirst();
    }
}
