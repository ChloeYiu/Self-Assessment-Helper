package com.helper.pipeline.selfdirectedinvestment.assembly;

import com.helper.config.TaxYear;
import com.helper.income.config.SecurityConfigEnums.DividendCalculationMethodType;
import com.helper.income.config.SecurityConfigs;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentIssueCode;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentPipelineInput;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentSourceType;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentSourceInput;
import com.helper.pipeline.selfdirectedinvestment.consolidation.PreparedSource;
import com.helper.pipeline.selfdirectedinvestment.consolidation.SourceConsolidationResult;
import com.helper.pipeline.selfdirectedinvestment.consolidation.SourceConsolidator;
import com.helper.pipeline.selfdirectedinvestment.importer.SelfDirectedInvestmentSourceResult;
import com.helper.pipeline.selfdirectedinvestment.importer.ibkr.IbkrSelfDirectedInvestmentSourceFactory;
import com.helper.pipeline.selfdirectedinvestment.support.SecuritySupportResolver;
import com.helper.pipeline.selfdirectedinvestment.support.SecuritySupportResult;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.source.SourceFactoryDispatcher;
import com.helper.pipeline.source.Source;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Coordinates broker imports, support resolution, and cross-broker consolidation for one tax run. */
public class InvestmentAssemblyPipeline {
    private static final String ISSUE_SOURCE = "investment-assembly-pipeline";
    private static final Map<SelfDirectedInvestmentSourceType, SourceFactory<
            SelfDirectedInvestmentSourceInput,
            SelfDirectedInvestmentSourceResult>> SOURCE_FACTORIES_BY_SOURCE = Map.of(
                    SelfDirectedInvestmentSourceType.IBKR,
                    new IbkrSelfDirectedInvestmentSourceFactory());

    private final SecurityConfigs securityConfigs;
    private final Set<DividendCalculationMethodType> executableDividendMethods;
    private final SourceFactoryDispatcher<
            SelfDirectedInvestmentSourceType,
            SelfDirectedInvestmentSourceInput,
            SelfDirectedInvestmentSourceResult> sourceFactoryDispatcher;
    private final SecuritySupportResolver securitySupportResolver;
    private final SourceConsolidator sourceConsolidator;

    /** Creates the assembly pipeline with the application's registered broker source factories. */
    public InvestmentAssemblyPipeline() throws IOException {
        this(
                SecurityConfigs.load(),
                Set.of(DividendCalculationMethodType.NON_UK_ACCUMULATING_FUND),
                SOURCE_FACTORIES_BY_SOURCE,
                new SecuritySupportResolver(),
                new SourceConsolidator());
    }

    /**
     * Creates the investment-assembly coordinator from shared tax configuration and broker factories.
     *
     * @param securityConfigs tax treatment configuration by ISIN
     * @param executableDividendMethods dividend methods executable in this application path
     * @param sourceFactories broker source factories registered for this pipeline
     * @param securitySupportResolver security support resolver
     * @param sourceConsolidator source fact consolidator
     */
    public InvestmentAssemblyPipeline(
            SecurityConfigs securityConfigs,
            Set<DividendCalculationMethodType> executableDividendMethods,
            Map<SelfDirectedInvestmentSourceType, SourceFactory<
                    SelfDirectedInvestmentSourceInput,
                    SelfDirectedInvestmentSourceResult>> sourceFactories,
            SecuritySupportResolver securitySupportResolver,
            SourceConsolidator sourceConsolidator
    ) {
        this.securityConfigs = Objects.requireNonNull(securityConfigs, "securityConfigs");
        this.executableDividendMethods = Set.copyOf(
                Objects.requireNonNull(executableDividendMethods, "executableDividendMethods"));
        this.sourceFactoryDispatcher = new SourceFactoryDispatcher<>(Objects.requireNonNull(
                sourceFactories, "sourceFactories"));
        this.securitySupportResolver = Objects.requireNonNull(securitySupportResolver, "securitySupportResolver");
        this.sourceConsolidator = Objects.requireNonNull(sourceConsolidator, "sourceConsolidator");
    }

    /**
     * Imports every selected broker, resolves support for each raw import, and consolidates once.
     *
     * @param taxYear tax year that determines source coverage and holding boundaries
     * @param input shared opening state and broker-specific import inputs
     * @return consolidated facts and non-fatal review issues
     * @throws IOException when a configured provider source cannot be read
     * @throws InterruptedException when provider retrieval is interrupted
     */
    public SourceConsolidationResult assemble(TaxYear taxYear, SelfDirectedInvestmentPipelineInput input)
            throws IOException, InterruptedException {
        Objects.requireNonNull(taxYear, "taxYear");
        Objects.requireNonNull(input, "input");
        List<PreparedSource> preparedSources = new ArrayList<>();
        List<Issue> assemblyIssues = new ArrayList<>();

        for (Map.Entry<SelfDirectedInvestmentSourceType, SelfDirectedInvestmentSourceInput> entry
                : input.getSourceInputs().entrySet()) {
            Optional<Source<SelfDirectedInvestmentSourceResult>> source = sourceFactoryDispatcher.createSource(
                    entry.getKey(), entry.getValue());
            if (source.isEmpty()) {
                assemblyIssues.add(unregisteredSourceIssue(entry.getKey()));
                continue;
            }
            for (SelfDirectedInvestmentSourceResult importResult : source.get().runImport()) {
                SecuritySupportResult supportResult = securitySupportResolver.resolveDividendSupport(
                        importResult.securities(),
                        securityConfigs,
                        executableDividendMethods);
                preparedSources.add(new PreparedSource(importResult, supportResult));
            }
        }

        SourceConsolidationResult consolidatedResult = sourceConsolidator.consolidate(
                taxYear, preparedSources, input);
        assemblyIssues.addAll(consolidatedResult.issues());
        return new SourceConsolidationResult(
                consolidatedResult.taxYear(),
                consolidatedResult.securities(),
                assemblyIssues);
    }

    private static Issue unregisteredSourceIssue(SelfDirectedInvestmentSourceType source) {
        return new Issue(
                SelfDirectedInvestmentIssueCode.SOURCE_NOT_REGISTERED,
                IssueSeverity.ERROR,
                ISSUE_SOURCE,
                Map.of("source", source.name()));
    }
}
