package com.helper.pipeline.selfdirectedinvestment;

import com.helper.calculations.TaxCalculationRequest;
import com.helper.issue.Issue;
import com.helper.pipeline.TaxPipeline;
import com.helper.pipeline.selfdirectedinvestment.assembly.InvestmentAssemblyPipeline;
import com.helper.pipeline.selfdirectedinvestment.consolidation.SourceConsolidationResult;
import com.helper.pipeline.selfdirectedinvestment.dividend.InvestmentDividendPipeline;
import com.helper.pipeline.selfdirectedinvestment.dividend.InvestmentDividendResult;
import com.helper.support.registry.Registry;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Prepares self-directed investment sources from one shared investment assembly pass.
 *
 * <p>The current implementation prepares dividends. Future capital-gain preparation reuses the
 * same consolidated source result before this pipeline returns its result.</p>
 */
public final class SelfDirectedInvestmentPipeline implements TaxPipeline {
    private final SelfDirectedInvestmentPipelineInput input;
    private final InvestmentAssemblyPipeline assemblyPipeline;
    private final InvestmentDividendPipeline dividendPipeline;

    /** Creates the investment pipeline for the selected broker-source inputs. */
    public SelfDirectedInvestmentPipeline(SelfDirectedInvestmentPipelineInput input, Registry registry)
            throws IOException {
        Registry runRegistry = Objects.requireNonNull(registry, "registry");
        this.input = Objects.requireNonNull(input, "input");
        this.assemblyPipeline = new InvestmentAssemblyPipeline();
        this.dividendPipeline = new InvestmentDividendPipeline(runRegistry);
    }

    @Override
    public SelfDirectedInvestmentPipelineResult run(TaxCalculationRequest request)
            throws IOException, InterruptedException {
        TaxCalculationRequest calculationRequest = Objects.requireNonNull(request, "request");
        SourceConsolidationResult sourceResult = assemblyPipeline.assemble(calculationRequest.taxYear(), input);
        InvestmentDividendResult dividendResult = dividendPipeline.prepare(sourceResult);
        List<Issue> issues = new ArrayList<>(sourceResult.issues());
        issues.addAll(dividendResult.issues());
        return new SelfDirectedInvestmentPipelineResult(List.of(), dividendResult.dividendSources(), issues);
    }
}
