package com.helper.pipeline.foreignsavings;

import com.helper.calculations.TaxCalculationRequest;
import com.helper.pipeline.TaxPipeline;
import com.helper.pipeline.foreignsavings.citi.CitiForeignSavingsSourceFactory;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.source.SourceFactoryDispatcher;
import com.helper.pipeline.source.SourceFlow;
import com.helper.support.registry.Registry;
import com.helper.support.registry.RegistryKeys;
import java.io.IOException;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Coordinates selected foreign-savings source importers and the result assembler. */
public final class ForeignSavingsPipeline implements TaxPipeline {
    private static final String ISSUE_SOURCE = "foreign-savings-pipeline";
    private static final Map<ForeignSavingsSource, SourceFactory<
            ForeignSavingsSourceInput,
            ForeignSavingsSourceResult>> SOURCE_FACTORIES_BY_SOURCE = Map.of(
                    ForeignSavingsSource.CITI,
                    new CitiForeignSavingsSourceFactory());

    private final Registry registry;
    private final ForeignSavingsPipelineInput input;
    private final SourceFactoryDispatcher<
            ForeignSavingsSource,
            ForeignSavingsSourceInput,
            ForeignSavingsSourceResult> sourceFactoryDispatcher;
    private final ForeignSavingsResultAssembler resultAssembler;

    /** Creates the registry-bound foreign-savings pipeline. */
    public ForeignSavingsPipeline(Registry registry) {
        this(
                registry,
                Objects.requireNonNull(registry, "registry")
                        .require(RegistryKeys.FOREIGN_SAVINGS_PIPELINE_INPUT),
                SOURCE_FACTORIES_BY_SOURCE,
                new ForeignSavingsResultAssembler());
    }

    ForeignSavingsPipeline(
            Registry registry,
            ForeignSavingsPipelineInput input,
            Map<ForeignSavingsSource, SourceFactory<
                    ForeignSavingsSourceInput,
                    ForeignSavingsSourceResult>> sourceFactories,
            ForeignSavingsResultAssembler resultAssembler
    ) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.input = Objects.requireNonNull(input, "input");
        this.sourceFactoryDispatcher = new SourceFactoryDispatcher<>(Objects.requireNonNull(
                sourceFactories, "sourceFactories"));
        this.resultAssembler = Objects.requireNonNull(resultAssembler, "resultAssembler");
    }

    /** Runs the configured Citi import and foreign-savings result-assembly steps. */
    @Override
    public ForeignSavingsPipelineResult run(TaxCalculationRequest request)
            throws IOException, InterruptedException {
        Objects.requireNonNull(request, "request");
        List<ForeignSavingsSourceResult> sourceResults = new ArrayList<>();
        List<Issue> issues = new ArrayList<>();
        for (Map.Entry<ForeignSavingsSource, ForeignSavingsSourceInput> entry
                : input.getSourceInputs().entrySet()) {
            Optional<SourceFlow<ForeignSavingsSourceResult>> sourceFlow =
                    sourceFactoryDispatcher.createSourceFlow(entry.getKey(), entry.getValue());
            if (sourceFlow.isEmpty()) {
                issues.add(unregisteredSourceIssue(entry.getKey()));
                continue;
            }
            sourceResults.addAll(sourceFlow.get().runImport());
        }
        ForeignSavingsPipelineResult assembledResult = resultAssembler.assemble(
                request.taxYear(), sourceResults, registry);
        issues.addAll(assembledResult.issues());
        return new ForeignSavingsPipelineResult(assembledResult.foreignSavingSources(), issues);
    }

    private static Issue unregisteredSourceIssue(ForeignSavingsSource source) {
        return new Issue(
                ForeignSavingsIssueCode.SOURCE_NOT_REGISTERED,
                IssueSeverity.ERROR,
                ISSUE_SOURCE,
                Map.of("source", source.name()));
    }
}
