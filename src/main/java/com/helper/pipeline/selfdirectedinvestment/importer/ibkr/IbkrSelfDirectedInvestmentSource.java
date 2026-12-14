package com.helper.pipeline.selfdirectedinvestment.importer.ibkr;
import com.helper.pipeline.selfdirectedinvestment.importer.ibkr.IbkrImportInput;
import com.helper.pipeline.selfdirectedinvestment.importer.ibkr.IbkrImporter;


import com.helper.pipeline.selfdirectedinvestment.importer.SelfDirectedInvestmentSourceResult;
import com.helper.pipeline.source.SourceFlow;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/** Imports one selected IBKR broker source into raw self-directed investment facts. */
public final class IbkrSelfDirectedInvestmentSource implements SourceFlow<SelfDirectedInvestmentSourceResult> {
    private final IbkrImportInput sourceInput;
    private final IbkrImporter importer;

    /** Creates the IBKR source flow for one explicit Flex import request. */
    public IbkrSelfDirectedInvestmentSource(IbkrImportInput sourceInput, IbkrImporter importer) {
        this.sourceInput = Objects.requireNonNull(sourceInput, "sourceInput");
        this.importer = Objects.requireNonNull(importer, "importer");
    }

    /** Imports the selected IBKR account facts. */
    @Override
    public List<SelfDirectedInvestmentSourceResult> runImport() throws IOException, InterruptedException {
        return List.of(importer.importSource(sourceInput));
    }
}
