package com.helper.pipeline;

import com.helper.pipeline.foreignbank.ForeignBankPipeline;
import com.helper.pipeline.foreignbank.ForeignBankPipelineInput;
import com.helper.pipeline.managedinvestment.ManagedInvestmentPipeline;
import com.helper.pipeline.managedinvestment.ManagedInvestmentPipelineInput;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentPipeline;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentPipelineInput;
import com.helper.pipeline.uksavings.UkSavingsPipeline;
import com.helper.pipeline.uksavings.UkSavingsPipelineInput;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Top-level pipeline catalogue for one tax calculation configuration.
 *
 * <p>Unlike the per-run {@code Registry}, this class stores no user documents or calculated
 * values. It owns application composition: the supported pipeline types, their input contracts,
 * and pipeline factories.</p>
 */
public final class TaxPipelineCatalog {
    private final Map<TaxPipelineType, TaxPipelineDefinition<?>> definitionsByType;

    /** Creates a catalog from the application's pipeline definitions. */
    public TaxPipelineCatalog(Map<TaxPipelineType, TaxPipelineDefinition<?>> definitionsByType) {
        this.definitionsByType = Map.copyOf(Objects.requireNonNull(
                definitionsByType, "definitionsByType"));
    }

    /** Creates the application's currently supported top-level pipeline definitions. */
    public static TaxPipelineCatalog defaultCatalog() {
        return new TaxPipelineCatalog(Map.of(
                TaxPipelineType.SELF_DIRECTED_INVESTMENT,
                new TaxPipelineDefinition<>(
                        SelfDirectedInvestmentPipelineInput.class,
                        SelfDirectedInvestmentPipeline::new),
                TaxPipelineType.MANAGED_INVESTMENT,
                new TaxPipelineDefinition<>(
                        ManagedInvestmentPipelineInput.class,
                        ManagedInvestmentPipeline::new),
                TaxPipelineType.FOREIGN_BANK,
                new TaxPipelineDefinition<>(
                        ForeignBankPipelineInput.class,
                        ForeignBankPipeline::new),
                TaxPipelineType.UK_SAVINGS,
                new TaxPipelineDefinition<>(
                        UkSavingsPipelineInput.class,
                        UkSavingsPipeline::new)));
    }

    /** Returns the definition for one selected top-level pipeline. */
    public TaxPipelineDefinition<?> getDefinition(TaxPipelineType pipelineType) {
        TaxPipelineDefinition<?> definition = definitionsByType.get(
                Objects.requireNonNull(pipelineType, "pipelineType"));
        if (definition == null) {
            throw new IllegalArgumentException("pipeline type is not defined: " + pipelineType);
        }
        return definition;
    }

    /** Returns every top-level pipeline type supported by this application composition. */
    public Set<TaxPipelineType> getPipelineTypes() {
        return definitionsByType.keySet();
    }
}
