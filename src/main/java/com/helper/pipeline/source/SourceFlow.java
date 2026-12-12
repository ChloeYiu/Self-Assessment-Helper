package com.helper.pipeline.source;

import java.io.IOException;
import java.util.List;

/** Imports one prepared provider source into typed source results. */
@FunctionalInterface
public interface SourceFlow<R> {
    /**
     * Runs the prepared provider import.
     *
     * @return source results produced by the provider import
     * @throws IOException when the source cannot be read
     * @throws InterruptedException when source retrieval is interrupted
     */
    List<R> runImport() throws IOException, InterruptedException;
}
