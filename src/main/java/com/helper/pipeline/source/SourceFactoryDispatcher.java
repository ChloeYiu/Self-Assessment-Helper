package com.helper.pipeline.source;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Selects a typed source flow from one pipeline's source-factory registrations. */
public final class SourceFactoryDispatcher<S, I, R> {
    private final Map<S, SourceFactory<I, R>> factoriesBySource;

    /**
     * Creates an immutable dispatcher from one pipeline's supported source factories.
     *
     * @param factoriesBySource source identities and their factories
     */
    public SourceFactoryDispatcher(Map<S, SourceFactory<I, R>> factoriesBySource) {
        this.factoriesBySource = Map.copyOf(Objects.requireNonNull(
                factoriesBySource, "factoriesBySource"));
    }

    /**
     * Creates the flow registered for one source and its opaque source input.
     *
     * <p>An absent result means the source is not registered for this pipeline. The caller decides
     * how to report that condition because only it owns the applicable issue code.</p>
     *
     * @param source source identity selected for the pipeline run
     * @param sourceInput source-specific input selected for the pipeline run
     * @return the registered source flow, or empty when no factory is registered
     */
    public Optional<SourceFlow<R>> createSourceFlow(S source, I sourceInput) {
        SourceFactory<I, R> factory = factoriesBySource.get(Objects.requireNonNull(source, "source"));
        if (factory == null) {
            return Optional.empty();
        }
        return Optional.of(Objects.requireNonNull(
                factory.create(Objects.requireNonNull(sourceInput, "sourceInput")), "sourceFlow"));
    }
}
