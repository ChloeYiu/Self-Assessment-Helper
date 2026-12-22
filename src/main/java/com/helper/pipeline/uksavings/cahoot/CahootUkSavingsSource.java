package com.helper.pipeline.uksavings.cahoot;

import com.helper.pipeline.source.Source;
import com.helper.pipeline.uksavings.UkSavingsSourceResult;
import java.io.IOException;
import java.util.List;

/** Imports the selected Cahoot annual summary into UK savings source results. */
public final class CahootUkSavingsSource implements Source<UkSavingsSourceResult> {
    public CahootUkSavingsSource(CahootSourceInput input, CahootSummaryImporter importer) {
    }

    @Override
    public List<UkSavingsSourceResult> runImport() throws IOException {
        throw new UnsupportedOperationException();
    }
}
