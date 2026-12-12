package com.helper.pipeline.source;

/** Creates one source flow for a registered pipeline source and its opaque input. */
@FunctionalInterface
public interface SourceFactory<I, R> {
    /**
     * Creates a source flow for one selected source input.
     *
     * @param sourceInput source-specific input supplied for one calculation run
     * @return the source flow that imports from the supplied input
     */
    SourceFlow<R> create(I sourceInput);
}
