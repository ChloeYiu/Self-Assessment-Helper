package com.helper.pipeline.source;

/** Creates one source for a registered pipeline source and its opaque input. */
@FunctionalInterface
public interface SourceFactory<I, R> {
    /**
     * Creates a source for one selected source input.
     *
     * @param sourceInput source-specific input supplied for one calculation run
     * @return the source that imports from the supplied input
     */
    Source<R> create(I sourceInput);
}
