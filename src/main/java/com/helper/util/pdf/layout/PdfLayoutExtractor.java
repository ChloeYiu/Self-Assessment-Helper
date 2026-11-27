package com.helper.util.pdf.layout;

import com.helper.util.pdf.Pdf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

/**
 * Reads one PDF as positioned text.
 *
 * <p>This class does not infer tables or tax facts. Callers use the returned layout evidence with
 * their provider-specific table definitions.</p>
 */
public final class PdfLayoutExtractor {
    private PdfLayoutExtractor() {
    }

    /**
     * Extracts layout evidence from a PDF.
     *
     * @param pdf source content to read
     * @return positioned text boxes
     * @throws IOException if PDFBox cannot read the source document
     */
    public static PdfLayoutDocument extract(Pdf pdf) throws IOException {
        Pdf source = Objects.requireNonNull(pdf, "pdf");
        try (PDDocument document = Loader.loadPDF(source.getBytes())) {
            List<PdfTextBox> textBoxes = extractTextBoxes(document);
            return new PdfLayoutDocument(source.getFileName(), textBoxes);
        }
    }

    private static List<PdfTextBox> extractTextBoxes(PDDocument document) throws IOException {
        PositionedTextStripper stripper = new PositionedTextStripper();
        stripper.setSortByPosition(true);
        stripper.getText(document);
        return stripper.textBoxes();
    }

    private static final class PositionedTextStripper extends PDFTextStripper {
        private final List<PdfTextBox> textBoxes = new ArrayList<>();

        private PositionedTextStripper() throws IOException {
        }

        @Override
        protected void writeString(String text, List<TextPosition> positions) throws IOException {
            if (!text.isBlank() && !positions.isEmpty()) {
                textBoxes.add(toTextBox(getCurrentPageNo(), text, positions));
            }
            super.writeString(text, positions);
        }

        private List<PdfTextBox> textBoxes() {
            return List.copyOf(textBoxes);
        }
    }

    private static PdfTextBox toTextBox(int pageNumber, String text, List<TextPosition> positions) {
        TextPosition firstPosition = positions.getFirst();
        float left = firstPosition.getXDirAdj();
        float top = firstPosition.getYDirAdj();
        float right = firstPosition.getXDirAdj() + firstPosition.getWidthDirAdj();
        float bottom = firstPosition.getYDirAdj() + firstPosition.getHeightDir();
        for (TextPosition position : positions) {
            left = Math.min(left, position.getXDirAdj());
            top = Math.min(top, position.getYDirAdj());
            right = Math.max(right, position.getXDirAdj() + position.getWidthDirAdj());
            bottom = Math.max(bottom, position.getYDirAdj() + position.getHeightDir());
        }
        return new PdfTextBox(pageNumber, text, left, top, right, bottom);
    }

}
