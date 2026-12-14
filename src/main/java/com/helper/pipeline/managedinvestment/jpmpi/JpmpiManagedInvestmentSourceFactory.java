package com.helper.pipeline.managedinvestment.jpmpi;
import com.helper.pipeline.managedinvestment.jpmpi.JpmpiImporter;
import com.helper.pipeline.managedinvestment.jpmpi.JpmpiSourceInput;
import com.helper.pipeline.managedinvestment.ManagedInvestmentSourceInput;
import com.helper.pipeline.managedinvestment.ManagedInvestmentSourceResult;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.source.SourceFlow;
import java.util.Objects;

/** Creates JPMPI source flows from JPMPI-specific managed-investment input. */
public final class JpmpiManagedInvestmentSourceFactory
        implements SourceFactory<ManagedInvestmentSourceInput, ManagedInvestmentSourceResult> {
    private final JpmpiImporter importer;

    /** Creates the factory with the default JPMPI importer. */
    public JpmpiManagedInvestmentSourceFactory() {
        this(new JpmpiImporter());
    }

    /** Creates the factory with a JPMPI importer. */
    public JpmpiManagedInvestmentSourceFactory(JpmpiImporter importer) {
        this.importer = Objects.requireNonNull(importer, "importer");
    }

    /** Creates a flow when the supplied input is a JPMPI source input. */
    @Override
    public SourceFlow<ManagedInvestmentSourceResult> create(ManagedInvestmentSourceInput sourceInput) {
        if (!(Objects.requireNonNull(sourceInput, "sourceInput") instanceof JpmpiSourceInput)) {
            throw new IllegalArgumentException("JPMPI source requires JpmpiSourceInput");
        }
        return new JpmpiManagedInvestmentSource((JpmpiSourceInput) sourceInput, importer);
    }
}
