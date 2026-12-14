package com.helper.pipeline.foreignbank.citi;
import com.helper.pipeline.foreignbank.citi.CitiForeignBankSourceInput;
import com.helper.pipeline.foreignbank.citi.CitiStatementImporter;


import com.helper.ingestion.transaction.citi.CitiStatementMapper;
import com.helper.pipeline.foreignbank.ForeignBankSourceInput;
import com.helper.pipeline.foreignbank.ForeignBankSourceResult;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.source.SourceFlow;
import java.util.Objects;

/** Creates Citi foreign-bank source flows from Citi-specific source input. */
public final class CitiForeignBankSourceFactory
        implements SourceFactory<ForeignBankSourceInput, ForeignBankSourceResult> {
    private final CitiStatementMapper statementMapper;
    private final CitiStatementImporter statementImporter;

    /** Creates the factory with the default Citi statement stages. */
    public CitiForeignBankSourceFactory() {
        this(new CitiStatementMapper(), new CitiStatementImporter());
    }

    /** Creates the factory with Citi statement stages. */
    public CitiForeignBankSourceFactory(
            CitiStatementMapper statementMapper,
            CitiStatementImporter statementImporter
    ) {
        this.statementMapper = Objects.requireNonNull(statementMapper, "statementMapper");
        this.statementImporter = Objects.requireNonNull(statementImporter, "statementImporter");
    }

    /** Creates a flow when the supplied input is a Citi foreign-bank source input. */
    @Override
    public SourceFlow<ForeignBankSourceResult> create(ForeignBankSourceInput sourceInput) {
        if (!(Objects.requireNonNull(sourceInput, "sourceInput")
                instanceof CitiForeignBankSourceInput)) {
            throw new IllegalArgumentException("Citi source requires CitiForeignBankSourceInput");
        }
        return new CitiForeignBankSource(
                (CitiForeignBankSourceInput) sourceInput,
                statementMapper,
                statementImporter);
    }
}
