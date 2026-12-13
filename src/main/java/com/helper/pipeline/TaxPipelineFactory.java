package com.helper.pipeline;

import com.helper.support.registry.Registry;
import java.io.IOException;

/** Creates one top-level pipeline from its typed input and shared run resources. */
@FunctionalInterface
public interface TaxPipelineFactory<I extends TaxPipelineInput> {
    TaxPipeline create(I input, Registry registry) throws IOException;
}
