package com.helper.pipeline.uksavings.cahoot;

import com.helper.ingestion.taxstatement.cahoot.CahootSummaryMapper;
import com.helper.util.pdf.text.PdfTextExtractor;
import java.io.IOException;
import java.util.Objects;

/** Runs PDF text extraction and mapping for one selected Cahoot summary. */
public final class CahootSummaryImporter {
    private final CahootSummaryMapper mapper;

    public CahootSummaryImporter(CahootSummaryMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    public CahootSourceResult importSummary(CahootSourceInput input) throws IOException {
        return mapper.map(PdfTextExtractor.extract(
                Objects.requireNonNull(input, "input").pdf()));
    }
}
