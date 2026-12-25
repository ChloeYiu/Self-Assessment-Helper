package com.helper.pipeline.uksavings;

import com.helper.calculations.TaxCalculationRequest;
import com.helper.pipeline.TaxPipeline;
import com.helper.pipeline.source.Source;
import com.helper.pipeline.source.SourceFactory;
import com.helper.pipeline.source.SourceFactoryDispatcher;
import com.helper.pipeline.uksavings.cahoot.CahootUkSavingsSourceFactory;
import com.helper.support.registry.Registry;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Coordinates selected UK savings sources and assembles their annual interest. */
public final class UkSavingsPipeline implements TaxPipeline {
    private static final Map<UkSavingsSourceType, SourceFactory<
            UkSavingsSourceInput, UkSavingsSourceResult>> SOURCE_FACTORIES = Map.of(
                    UkSavingsSourceType.CAHOOT, new CahootUkSavingsSourceFactory());

    private final UkSavingsPipelineInput input;
    private final SourceFactoryDispatcher<UkSavingsSourceType,
            UkSavingsSourceInput, UkSavingsSourceResult> sourceFactoryDispatcher;
    private final UkSavingsResultAssembler resultAssembler;

    public UkSavingsPipeline(UkSavingsPipelineInput input, Registry registry) {
        Objects.requireNonNull(registry, "registry");
        this.input = Objects.requireNonNull(input, "input");
        this.sourceFactoryDispatcher = new SourceFactoryDispatcher<>(SOURCE_FACTORIES);
        this.resultAssembler = new UkSavingsResultAssembler();
    }

    @Override
    public UkSavingsPipelineResult run(TaxCalculationRequest request)
            throws IOException, InterruptedException {
        Objects.requireNonNull(request, "request");
        List<UkSavingsSourceResult> sourceResults = new ArrayList<>();
        List<Issue> issues = new ArrayList<>();
        for (Map.Entry<UkSavingsSourceType, UkSavingsSourceInput> entry : input.sourceInputs().entrySet()) {
            Optional<Source<UkSavingsSourceResult>> source = sourceFactoryDispatcher.createSource(
                    entry.getKey(), entry.getValue());
            if (source.isEmpty()) {
                issues.add(new Issue(
                        UkSavingsIssueCode.SOURCE_NOT_REGISTERED,
                        IssueSeverity.ERROR,
                        "uk-savings-pipeline",
                        Map.of("source", entry.getKey().name())));
                continue;
            }
            sourceResults.addAll(source.get().runImport());
        }
        UkSavingsPipelineResult assembled = resultAssembler.assemble(request.taxYear(), sourceResults);
        issues.addAll(assembled.issues());
        return new UkSavingsPipelineResult(
                assembled.grossInterestGbp(), assembled.accountInterest(),
                assembled.ukSavingSources(), List.copyOf(issues));
    }
}
