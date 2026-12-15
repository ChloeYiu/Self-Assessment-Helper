package com.helper.pipeline.selfdirectedinvestment.importer.ibkr;
import com.helper.pipeline.selfdirectedinvestment.importer.ibkr.IbkrImportInput;
import com.helper.pipeline.selfdirectedinvestment.importer.ibkr.IbkrImporter;


import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentSourceInput;
import com.helper.pipeline.selfdirectedinvestment.importer.SelfDirectedInvestmentSourceResult;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.source.Source;
import java.util.Objects;

/** Creates IBKR self-directed investment source flows from IBKR-specific import inputs. */
public final class IbkrSelfDirectedInvestmentSourceFactory
        implements SourceFactory<SelfDirectedInvestmentSourceInput, SelfDirectedInvestmentSourceResult> {
    private final IbkrImporter importer;

    /** Creates the factory with the default IBKR importer. */
    public IbkrSelfDirectedInvestmentSourceFactory() {
        this(new IbkrImporter());
    }

    /** Creates the factory with an IBKR importer. */
    IbkrSelfDirectedInvestmentSourceFactory(IbkrImporter importer) {
        this.importer = Objects.requireNonNull(importer, "importer");
    }

    /** Creates a flow when the supplied input is an IBKR import request. */
    @Override
    public Source<SelfDirectedInvestmentSourceResult> create(SelfDirectedInvestmentSourceInput sourceInput) {
        return new IbkrSelfDirectedInvestmentSource(requireIbkrInput(sourceInput), importer);
    }

    private static IbkrImportInput requireIbkrInput(SelfDirectedInvestmentSourceInput sourceInput) {
        if (Objects.requireNonNull(sourceInput, "sourceInput") instanceof IbkrImportInput ibkrInput) {
            return ibkrInput;
        }
        throw new IllegalArgumentException("IBKR source requires IbkrImportInput");
    }
}
