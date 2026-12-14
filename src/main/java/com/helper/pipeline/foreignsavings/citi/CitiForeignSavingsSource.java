package com.helper.pipeline.foreignsavings.citi;
import com.helper.pipeline.foreignsavings.citi.CitiForeignSavingsSourceInput;
import com.helper.pipeline.foreignsavings.citi.CitiStatementImporter;


import com.helper.ingestion.transaction.citi.CitiStatementMapper;
import com.helper.pipeline.foreignsavings.ForeignSavingsSourceResult;
import com.helper.pipeline.source.SourceFlow;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Imports selected Citi statements into foreign-savings source results. */
public final class CitiForeignSavingsSource implements SourceFlow<ForeignSavingsSourceResult> {
    private final CitiForeignSavingsSourceInput sourceInput;
    private final CitiStatementMapper statementMapper;
    private final CitiStatementImporter statementImporter;

    /** Creates the Citi source flow with its selected input and statement stages. */
    public CitiForeignSavingsSource(
            CitiForeignSavingsSourceInput sourceInput,
            CitiStatementMapper statementMapper,
            CitiStatementImporter statementImporter
    ) {
        this.sourceInput = Objects.requireNonNull(sourceInput, "sourceInput");
        this.statementMapper = Objects.requireNonNull(statementMapper, "statementMapper");
        this.statementImporter = Objects.requireNonNull(statementImporter, "statementImporter");
    }

    /** Maps and imports every selected Citi statement. */
    @Override
    public List<ForeignSavingsSourceResult> runImport() throws IOException {
        List<ForeignSavingsSourceResult> sourceResults = new ArrayList<>();
        for (var pdf : sourceInput.getPdfs()) {
            sourceResults.add(statementImporter.importSource(statementMapper.mapPdf(pdf)));
        }
        return List.copyOf(sourceResults);
    }
}
