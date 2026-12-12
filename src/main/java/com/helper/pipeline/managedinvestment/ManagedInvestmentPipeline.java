package com.helper.pipeline.managedinvestment;

import com.helper.calculations.TaxCalculationRequest;
import com.helper.pipeline.TaxPipeline;
import com.helper.pipeline.managedinvestment.jpmpi.JpmpiManagedInvestmentSourceFactory;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.source.SourceFactoryDispatcher;
import com.helper.pipeline.source.SourceFlow;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.support.registry.Registry;
import com.helper.support.registry.RegistryKeys;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Prepares source results from selected managed-investment providers.
 *
 * <p>Source selection is supplied through the run registry.</p>
 */
public final class ManagedInvestmentPipeline implements TaxPipeline {
    private static final String ISSUE_SOURCE = "managed-investment-pipeline";
    private static final Map<ManagedInvestmentSource, SourceFactory<
            ManagedInvestmentSourceInput,
            ManagedInvestmentSourceResult>> SOURCE_FACTORIES_BY_SOURCE = Map.of(
                    ManagedInvestmentSource.JPMPI,
                    new JpmpiManagedInvestmentSourceFactory());

    private final ManagedInvestmentPipelineInput input;
    private final SourceFactoryDispatcher<
            ManagedInvestmentSource,
            ManagedInvestmentSourceInput,
            ManagedInvestmentSourceResult> sourceFactoryDispatcher;
    private final ManagedInvestmentResultAssembler resultAssembler;

    /** Creates the registry-bound managed-investment pipeline. */
    public ManagedInvestmentPipeline(Registry registry) {
        this(
                Objects.requireNonNull(registry, "registry")
                        .require(RegistryKeys.MANAGED_INVESTMENT_PIPELINE_INPUT),
                SOURCE_FACTORIES_BY_SOURCE,
                new ManagedInvestmentResultAssembler());
    }

    ManagedInvestmentPipeline(
            ManagedInvestmentPipelineInput input,
            Map<ManagedInvestmentSource, SourceFactory<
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
        for (Map.Entry<ManagedInvestmentSource, ManagedInvestmentSourceInput> entry
                : input.getSourceInputs().entrySet()) {
            Optional<SourceFlow<ManagedInvestmentSourceResult>> sourceFlow =
                    sourceFactoryDispatcher.createSourceFlow(entry.getKey(), entry.getValue());
            if (sourceFlow.isEmpty()) {
                issues.add(unregisteredSourceIssue(entry.getKey()));
                continue;
            }
            sourceResults.addAll(sourceFlow.get().runImport());
        }
        ManagedInvestmentPipelineResult assembledResult = resultAssembler.assemble(
                calculationRequest.taxYear(), sourceResults);
        issues.addAll(assembledResult.issues());
        return new ManagedInvestmentPipelineResult(assembledResult.reportedAmounts(), issues);
    }

    private static Issue unregisteredSourceIssue(ManagedInvestmentSource source) {
        return new Issue(
                ManagedInvestmentIssueCode.SOURCE_NOT_REGISTERED,
                IssueSeverity.ERROR,
                ISSUE_SOURCE,
                Map.of("source", source.name()));
    }
}
