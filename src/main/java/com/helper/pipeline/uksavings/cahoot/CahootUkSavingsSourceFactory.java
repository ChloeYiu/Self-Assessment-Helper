package com.helper.pipeline.uksavings.cahoot;

import com.helper.ingestion.taxstatement.cahoot.CahootSummaryMapper;
import com.helper.pipeline.source.Source;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.uksavings.UkSavingsSourceInput;
import com.helper.pipeline.uksavings.UkSavingsSourceResult;

/** Creates a Cahoot source flow from the selected UK savings input. */
public final class CahootUkSavingsSourceFactory
        implements SourceFactory<UkSavingsSourceInput, UkSavingsSourceResult> {
    public CahootUkSavingsSourceFactory() {
    }

    @Override
    public Source<UkSavingsSourceResult> create(UkSavingsSourceInput input) {
        if (!(input instanceof CahootSourceInput cahootInput)) {
            throw new IllegalArgumentException("Cahoot source requires CahootSourceInput");
        }
        return new CahootUkSavingsSource(
                cahootInput,
                new CahootSummaryImporter(new CahootSummaryMapper()));
    }
}
