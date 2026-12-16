package com.helper.pipeline.foreignbank;

import com.helper.calculations.TaxCalculationRequest;
import com.helper.pipeline.TaxPipeline;
import com.helper.pipeline.foreignbank.citi.CitiForeignBankSourceFactory;
import com.helper.pipeline.foreignbank.hsbchk.HsbcHkForeignBankSourceFactory;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.source.SourceFactoryDispatcher;
import com.helper.pipeline.source.Source;
import com.helper.support.registry.Registry;
import java.io.IOException;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Coordinates selected foreign-bank source importers and the result assembler. */
public final class ForeignBankPipeline implements TaxPipeline {
    private static final String ISSUE_SOURCE = "foreign-bank-pipeline";
    private static final Map<ForeignBankSourceType, SourceFactory<
            ForeignBankSourceInput,
            ForeignBankSourceResult>> SOURCE_FACTORIES_BY_SOURCE = Map.of(
                    ForeignBankSourceType.CITI,
                    new CitiForeignBankSourceFactory(),
                    ForeignBankSourceType.HSBC_HK,
                    new HsbcHkForeignBankSourceFactory());

    private final Registry registry;
    private final ForeignBankPipelineInput input;
    private final SourceFactoryDispatcher<
            ForeignBankSourceType,
            ForeignBankSourceInput,
            ForeignBankSourceResult> sourceFactoryDispatcher;
    private final ForeignBankResultAssembler resultAssembler;

    /** Creates the foreign-bank pipeline for its selected sources and shared resources. */
    public ForeignBankPipeline(ForeignBankPipelineInput input, Registry registry) {
        this(
                registry,
                input,
                SOURCE_FACTORIES_BY_SOURCE,
                new ForeignBankResultAssembler());
    }

    ForeignBankPipeline(
            Registry registry,
            ForeignBankPipelineInput input,
            Map<ForeignBankSourceType, SourceFactory<
                    ForeignBankSourceInput,
                    ForeignBankSourceResult>> sourceFactories,
            ForeignBankResultAssembler resultAssembler
    ) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.input = Objects.requireNonNull(input, "input");
        this.sourceFactoryDispatcher = new SourceFactoryDispatcher<>(Objects.requireNonNull(
                sourceFactories, "sourceFactories"));
        this.resultAssembler = Objects.requireNonNull(resultAssembler, "resultAssembler");
    }

    /** Runs selected foreign-bank imports and assembles their shared result. */
    @Override
    public ForeignBankPipelineResult run(TaxCalculationRequest request)
            throws IOException, InterruptedException {
        Objects.requireNonNull(request, "request");
        List<ForeignBankSourceResult> sourceResults = new ArrayList<>();
        List<Issue> issues = new ArrayList<>();
        for (Map.Entry<ForeignBankSourceType, ForeignBankSourceInput> entry
                : input.getSourceInputs().entrySet()) {
            Optional<Source<ForeignBankSourceResult>> source =
                    sourceFactoryDispatcher.createSource(entry.getKey(), entry.getValue());
            if (source.isEmpty()) {
                issues.add(unregisteredSourceIssue(entry.getKey()));
                continue;
            }
            sourceResults.addAll(source.get().runImport());
        }
        ForeignBankPipelineResult assembledResult = resultAssembler.assemble(
                request.taxYear(), sourceResults, registry);
        issues.addAll(assembledResult.issues());
        return new ForeignBankPipelineResult(assembledResult.foreignSavingSources(), issues);
    }

    private static Issue unregisteredSourceIssue(ForeignBankSourceType source) {
        return new Issue(
                ForeignBankIssueCode.SOURCE_NOT_REGISTERED,
                IssueSeverity.ERROR,
                ISSUE_SOURCE,
                Map.of("source", source.name()));
    }
}
