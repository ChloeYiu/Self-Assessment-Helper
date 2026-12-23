package com.helper.pipeline.uksavings.cahoot;

import com.helper.pipeline.source.Source;
import com.helper.pipeline.uksavings.UkSavingsSourceResult;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/** Imports the selected Cahoot annual summary into UK savings source results. */
public final class CahootUkSavingsSource implements Source<UkSavingsSourceResult> {
    private final CahootSourceInput input;
    private final CahootSummaryImporter importer;

    public CahootUkSavingsSource(CahootSourceInput input, CahootSummaryImporter importer) {
        this.input = Objects.requireNonNull(input, "input");
        this.importer = Objects.requireNonNull(importer, "importer");
    }

    @Override
    public List<UkSavingsSourceResult> runImport() throws IOException {
        return List.of(importer.importSummary(input));
    }
}
