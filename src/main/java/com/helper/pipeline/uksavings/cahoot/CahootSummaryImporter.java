package com.helper.pipeline.uksavings.cahoot;

import com.helper.ingestion.taxstatement.cahoot.CahootPdfProvider;
import com.helper.ingestion.taxstatement.cahoot.CahootSummaryMapper;
import java.io.IOException;

/** Runs PDF text extraction and mapping for one selected Cahoot summary. */
public final class CahootSummaryImporter {
    public CahootSummaryImporter(CahootPdfProvider pdfProvider, CahootSummaryMapper mapper) {
    }

    public CahootSourceResult importSummary(CahootSourceInput input) throws IOException {
        throw new UnsupportedOperationException();
    }
}
