package com.helper.calculations;

import com.helper.pipeline.IncomeAssembler;
import com.helper.pipeline.TaxPipeline;
import com.helper.pipeline.TaxPipelineInput;
import com.helper.pipeline.TaxPipelineCatalog;
import com.helper.pipeline.TaxPipelineDefinition;
import com.helper.pipeline.TaxPipelineResult;
import com.helper.pipeline.TaxPipelineType;
import com.helper.support.fx.FxRateProvider;
import com.helper.support.registry.Registry;
import com.helper.support.registry.RegistryKeys;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Top-level backend coordinator for one tax calculation run.
 *
 * It runs selected registered tax-pipeline domains with shared run resources.
 */
public class TaxCalculator {
    private final TaxCalculationRequest request;
    private final FxRateProvider fxRateProvider;
    private final TaxPipelineCatalog pipelineCatalog;
    private final Registry registry;

    /** Creates one calculator run using the application's default pipeline catalog. */
    public TaxCalculator(TaxCalculationRequest request) {
        this(request, new FxRateProvider(), TaxPipelineCatalog.defaultCatalog(), new Registry());
    }

    /** Creates one calculator run using the supplied top-level pipeline catalog. */
    public TaxCalculator(TaxCalculationRequest request, TaxPipelineCatalog pipelineCatalog) {
        this(request, new FxRateProvider(), pipelineCatalog, new Registry());
    }

    TaxCalculator(
            TaxCalculationRequest request,
            FxRateProvider fxRateProvider,
            TaxPipelineCatalog pipelineCatalog,
            Registry registry
    ) {
        this.request = Objects.requireNonNull(request, "request");
        this.fxRateProvider = Objects.requireNonNull(fxRateProvider, "fxRateProvider");
        this.pipelineCatalog = Objects.requireNonNull(pipelineCatalog, "pipelineCatalog");
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    /**
     * Returns the top-level pipeline domains defined for this application
     * instance.
     */
    public Set<TaxPipelineType> getAvailablePipelineTypes() {
        return pipelineCatalog.getPipelineTypes();
    }

    /** Runs every pipeline selected for this calculator instance. */
    public TaxCalculationResult run()
            throws IOException, InterruptedException {
        validatePipelineInputs();
        initializeSharedResources();
        return runPipelinesAndAssembleIncome();
    }

    private void validatePipelineInputs() {
        for (Map.Entry<TaxPipelineType, TaxPipelineInput> entry : request.pipelineInputs().entrySet()) {
            TaxPipelineType pipelineType = entry.getKey();
            TaxPipelineInput pipelineInput = entry.getValue();
            TaxPipelineDefinition<?> definition = pipelineCatalog.getDefinition(pipelineType);
            definition.validateInput(pipelineInput);
        }
    }

    private void initializeSharedResources()
            throws IOException, InterruptedException {
        if (!registry.contains(RegistryKeys.MONTHLY_FX_RATE_DOCUMENT)) {
            registry.put(
                    RegistryKeys.MONTHLY_FX_RATE_DOCUMENT,
                    fxRateProvider.fetchMonthlyRateDocument(request.taxYear()));
        }
        if (!registry.contains(RegistryKeys.YEARLY_FX_RATE_DOCUMENT)) {
            registry.put(
                    RegistryKeys.YEARLY_FX_RATE_DOCUMENT,
                    fxRateProvider.fetchYearlyRateDocument(request.taxYear()));
        }
    }

    private TaxCalculationResult runPipelinesAndAssembleIncome()
            throws IOException, InterruptedException {
        IncomeAssembler assembler = new IncomeAssembler(request.taxYear());

        for (TaxPipelineType pipelineType : request.pipelineInputs().keySet()) {
            TaxPipelineDefinition<?> definition = pipelineCatalog.getDefinition(pipelineType);
            TaxPipelineInput pipelineInput = request.pipelineInputs().get(pipelineType);
            TaxPipeline pipeline = definition.createPipeline(pipelineInput, registry);
            TaxPipelineResult result = pipeline.run(request);
            assembler.add(result);
        }
        return assembler.build();
    }
}
