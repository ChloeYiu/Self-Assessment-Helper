package com.helper.pipeline.managedinvestment;

import com.helper.calculations.TaxCalculationRequest;
import com.helper.pipeline.TaxPipeline;
import com.helper.pipeline.managedinvestment.jpmpi.JpmpiManagedInvestmentSourceFactory;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.source.SourceFactoryDispatcher;
import com.helper.pipeline.source.Source;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.support.registry.Registry;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Prepares source results from selected managed-investment providers.
 *
 * <p>Source selection is supplied through the pipeline input.</p>
 */
public final class ManagedInvestmentPipeline implements TaxPipeline {
    private static final String ISSUE_SOURCE = "managed-investment-pipeline";
    private static final Map<ManagedInvestmentSourceType, SourceFactory<
            ManagedInvestmentSourceInput,
            ManagedInvestmentSourceResult>> SOURCE_FACTORIES_BY_SOURCE = Map.of(
                    ManagedInvestmentSourceType.JPMPI,
                    new JpmpiManagedInvestmentSourceFactory());

    private final ManagedInvestmentPipelineInput input;
    private final SourceFactoryDispatcher<
            ManagedInvestmentSourceType,
            ManagedInvestmentSourceInput,
            ManagedInvestmentSourceResult> sourceFactoryDispatcher;
    private final ManagedInvestmentResultAssembler resultAssembler;

    /** Creates the managed-investment pipeline for its selected sources and shared resources. */
    public ManagedInvestmentPipeline(ManagedInvestmentPipelineInput input, Registry registry) {
        this(
                input,
                SOURCE_FACTORIES_BY_SOURCE,
                new ManagedInvestmentResultAssembler());
    }

    ManagedInvestmentPipeline(
            ManagedInvestmentPipelineInput input,
            Map<ManagedInvestmentSourceType, SourceFactory<
                    ManagedInvestmentSourceInput,
                    ManagedInvestmentSourceResult>> sourceFactories,
            ManagedInvestmentResultAssembler resultAssembler
    ) {
        this.input = Objects.requireNonNull(input, "input");
        this.sourceFactoryDispatcher = new SourceFactoryDispatcher<>(Objects.requireNonNull(
                sourceFactories, "sourceFactories"));
        this.resultAssembler = Objects.requireNonNull(resultAssembler, "resultAssembler");
    }

    @Override
    public ManagedInvestmentPipelineResult run(TaxCalculationRequest request)
            throws IOException, InterruptedException {
        TaxCalculationRequest calculationRequest = Objects.requireNonNull(request, "request");
        List<ManagedInvestmentSourceResult> sourceResults = new ArrayList<>();
        List<Issue> issues = new ArrayList<>();
        for (Map.Entry<ManagedInvestmentSourceType, ManagedInvestmentSourceInput> entry
                : input.getSourceInputs().entrySet()) {
            Optional<Source<ManagedInvestmentSourceResult>> source =
                    sourceFactoryDispatcher.createSource(entry.getKey(), entry.getValue());
            if (source.isEmpty()) {
                issues.add(unregisteredSourceIssue(entry.getKey()));
                continue;
            }
            sourceResults.addAll(source.get().runImport());
        }
        ManagedInvestmentPipelineResult assembledResult = resultAssembler.assemble(
                calculationRequest.taxYear(), sourceResults);
        issues.addAll(assembledResult.issues());
        return new ManagedInvestmentPipelineResult(
                assembledResult.ukDividendSources(),
                assembledResult.foreignDividendSources(),
                assembledResult.ukSavingSources(),
                assembledResult.foreignSavingSources(),
                assembledResult.capitalGainSources(),
                issues);
    }

    private static Issue unregisteredSourceIssue(ManagedInvestmentSourceType source) {
        return new Issue(
                ManagedInvestmentIssueCode.SOURCE_NOT_REGISTERED,
                IssueSeverity.ERROR,
                ISSUE_SOURCE,
                Map.of("source", source.name()));
    }
}
