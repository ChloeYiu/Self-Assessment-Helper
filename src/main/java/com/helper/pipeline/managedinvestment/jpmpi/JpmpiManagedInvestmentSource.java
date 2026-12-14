package com.helper.pipeline.managedinvestment.jpmpi;
import com.helper.pipeline.managedinvestment.jpmpi.JpmpiImporter;
import com.helper.pipeline.managedinvestment.jpmpi.JpmpiSourceInput;

import com.helper.pipeline.managedinvestment.ManagedInvestmentSourceResult;
import com.helper.pipeline.source.SourceFlow;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Imports the selected JPMPI annual tax packs into managed-investment source results. */
public final class JpmpiManagedInvestmentSource implements SourceFlow<ManagedInvestmentSourceResult> {
    private final JpmpiSourceInput sourceInput;
    private final JpmpiImporter importer;

    /** Creates the JPMPI source flow with the selected input and provider importer. */
    public JpmpiManagedInvestmentSource(JpmpiSourceInput sourceInput, JpmpiImporter importer) {
        this.sourceInput = Objects.requireNonNull(sourceInput, "sourceInput");
        this.importer = Objects.requireNonNull(importer, "importer");
    }

    /** Imports every selected JPMPI tax pack. */
    @Override
    public List<ManagedInvestmentSourceResult> runImport() throws IOException {
        List<ManagedInvestmentSourceResult> sourceResults = new ArrayList<>();
        for (var pdf : sourceInput.getPdfs()) {
            sourceResults.add(importer.importSource(pdf));
        }
        return List.copyOf(sourceResults);
    }
}
