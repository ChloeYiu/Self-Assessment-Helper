package com.helper.pipeline.foreignbank.citi;
import com.helper.pipeline.foreignbank.citi.CitiForeignBankSourceInput;
import com.helper.pipeline.foreignbank.citi.CitiStatementImporter;


import com.helper.ingestion.transaction.citi.CitiStatementMapper;
import com.helper.pipeline.foreignbank.ForeignBankSourceResult;
import com.helper.pipeline.source.SourceFlow;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Imports selected Citi statements into foreign-bank source results. */
public final class CitiForeignBankSource implements SourceFlow<ForeignBankSourceResult> {
    private final CitiForeignBankSourceInput sourceInput;
    private final CitiStatementMapper statementMapper;
    private final CitiStatementImporter statementImporter;

    /** Creates the Citi source flow with its selected input and statement stages. */
    public CitiForeignBankSource(
            CitiForeignBankSourceInput sourceInput,
            CitiStatementMapper statementMapper,
            CitiStatementImporter statementImporter
    ) {
        this.sourceInput = Objects.requireNonNull(sourceInput, "sourceInput");
        this.statementMapper = Objects.requireNonNull(statementMapper, "statementMapper");
        this.statementImporter = Objects.requireNonNull(statementImporter, "statementImporter");
    }

    /** Maps and imports every selected Citi statement. */
    @Override
    public List<ForeignBankSourceResult> runImport() throws IOException {
        List<ForeignBankSourceResult> sourceResults = new ArrayList<>();
        for (var pdf : sourceInput.getPdfs()) {
            sourceResults.add(statementImporter.importSource(statementMapper.mapPdf(pdf)));
        }
        return List.copyOf(sourceResults);
    }
}
