package com.helper.pipeline.managedinvestment.jpmpi;

import com.helper.ingestion.taxstatement.jpmpi.JpmpiMapper;
import com.helper.util.pdf.Pdf;
import com.helper.util.pdf.text.PdfTextDocument;
import com.helper.util.pdf.text.PdfTextExtractor;
import java.io.IOException;
import java.util.Objects;

/**
 * Imports one J.P. Morgan Personal Investing annual source PDF into reported tax facts.
 */
public final class JpmpiImporter {
    private final JpmpiMapper mapper;

    /** Creates an importer with the deterministic JPMPI source mapper. */
    public JpmpiImporter() {
        this(new JpmpiMapper());
    }

    JpmpiImporter(JpmpiMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    /**
     * Imports reported facts from one selected JPMPI annual tax pack.
     *
     * @param pdf selected PDF content
     * @return provider-reported tax facts for that pack
     * @throws IOException if the selected PDF cannot be read
     */
    public JpmpiSourceResult importSource(Pdf pdf) throws IOException {
        PdfTextDocument textDocument = PdfTextExtractor.extract(Objects.requireNonNull(pdf, "pdf"));
        return mapper.map(textDocument);
    }
}
