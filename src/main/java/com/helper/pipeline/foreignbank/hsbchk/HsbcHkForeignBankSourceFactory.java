package com.helper.pipeline.foreignbank.hsbchk;

import com.helper.ingestion.transaction.hsbchk.HsbcHkStatementMapper;
import com.helper.pipeline.foreignbank.ForeignBankSourceInput;
import com.helper.pipeline.foreignbank.ForeignBankSourceResult;
import com.helper.pipeline.source.Source;
import com.helper.pipeline.source.SourceFactory;
import java.util.Objects;

/** Creates the HSBC Hong Kong source from its selected PDF input. */
public final class HsbcHkForeignBankSourceFactory
        implements SourceFactory<ForeignBankSourceInput, ForeignBankSourceResult> {
    private final HsbcHkStatementMapper mapper;
    private final HsbcHkStatementImporter importer;

    public HsbcHkForeignBankSourceFactory() {
        this(new HsbcHkStatementMapper(), new HsbcHkStatementImporter());
    }

    public HsbcHkForeignBankSourceFactory(HsbcHkStatementMapper mapper,
            HsbcHkStatementImporter importer) {
        this.mapper = Objects.requireNonNull(mapper, "mapper");
        this.importer = Objects.requireNonNull(importer, "importer");
    }

    @Override
    public Source<ForeignBankSourceResult> create(ForeignBankSourceInput sourceInput) {
        if (Objects.requireNonNull(sourceInput, "sourceInput")
                instanceof HsbcHkForeignBankSourceInput hsbcInput) {
            return new HsbcHkForeignBankSource(hsbcInput, mapper, importer);
        }
        throw new IllegalArgumentException("HSBC HK source requires HsbcHkForeignBankSourceInput");
    }
}
