package com.helper.pipeline.foreignsavings.citi;
import com.helper.pipeline.foreignsavings.citi.CitiForeignSavingsSourceInput;
import com.helper.pipeline.foreignsavings.citi.CitiStatementImporter;


import com.helper.ingestion.transaction.citi.CitiStatementMapper;
import com.helper.pipeline.foreignsavings.ForeignSavingsSourceInput;
import com.helper.pipeline.foreignsavings.ForeignSavingsSourceResult;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.source.SourceFlow;
import java.util.Objects;

/** Creates Citi foreign-savings source flows from Citi-specific source input. */
public final class CitiForeignSavingsSourceFactory
        implements SourceFactory<ForeignSavingsSourceInput, ForeignSavingsSourceResult> {
    private final CitiStatementMapper statementMapper;
    private final CitiStatementImporter statementImporter;

    /** Creates the factory with the default Citi statement stages. */
    public CitiForeignSavingsSourceFactory() {
        this(new CitiStatementMapper(), new CitiStatementImporter());
    }

    /** Creates the factory with Citi statement stages. */
    public CitiForeignSavingsSourceFactory(
            CitiStatementMapper statementMapper,
            CitiStatementImporter statementImporter
    ) {
        this.statementMapper = Objects.requireNonNull(statementMapper, "statementMapper");
        this.statementImporter = Objects.requireNonNull(statementImporter, "statementImporter");
    }

    /** Creates a flow when the supplied input is a Citi foreign-savings source input. */
    @Override
    public SourceFlow<ForeignSavingsSourceResult> create(ForeignSavingsSourceInput sourceInput) {
        if (!(Objects.requireNonNull(sourceInput, "sourceInput")
                instanceof CitiForeignSavingsSourceInput)) {
            throw new IllegalArgumentException("Citi source requires CitiForeignSavingsSourceInput");
        }
        return new CitiForeignSavingsSource(
                (CitiForeignSavingsSourceInput) sourceInput,
                statementMapper,
                statementImporter);
    }
}
