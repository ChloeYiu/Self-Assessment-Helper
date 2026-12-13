package com.helper.pipeline;

import com.helper.support.registry.Registry;
import java.io.IOException;
import java.util.Objects;

/**
 * Application definition for one top-level pipeline and its typed run input.
 *
 * <p>It validates a caller-supplied input and creates the matching pipeline. It never imports
 * a provider source itself.</p>
 *
 * @param <I> concrete input type required by the registered pipeline
 */
public final class TaxPipelineDefinition<I extends TaxPipelineInput> {
    private final Class<I> inputType;
    private final TaxPipelineFactory<I> pipelineFactory;

    /** Creates one application-level pipeline definition. */
    public TaxPipelineDefinition(
            Class<I> inputType,
            TaxPipelineFactory<I> pipelineFactory
    ) {
        this.inputType = Objects.requireNonNull(inputType, "inputType");
        this.pipelineFactory = Objects.requireNonNull(pipelineFactory, "pipelineFactory");
    }

    /** Validates that the caller supplied this pipeline's expected input type. */
    public void validateInput(TaxPipelineInput pipelineInput) {
        if (!inputType.isInstance(pipelineInput)) {
            throw new IllegalArgumentException("pipeline input must be " + inputType.getSimpleName());
        }
    }

    /** Creates this pipeline from its validated caller input and shared run resources. */
    public TaxPipeline createPipeline(TaxPipelineInput pipelineInput, Registry registry) throws IOException {
        validateInput(pipelineInput);
        return Objects.requireNonNull(
                pipelineFactory.create(inputType.cast(pipelineInput), Objects.requireNonNull(registry, "registry")),
                "taxPipeline");
    }
}
