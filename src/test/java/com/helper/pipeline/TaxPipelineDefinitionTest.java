package com.helper.pipeline;

import static org.junit.Assert.assertEquals;

import com.helper.support.registry.Registry;
import org.junit.Test;

public class TaxPipelineDefinitionTest {
    @Test
    public void createPipeline_passesTypedInputAndSharedRegistryToFactory() throws Exception {
        TestPipelineInput input = new TestPipelineInput();
        Registry registry = new Registry();
        TaxPipeline expectedPipeline = request -> null;
        TaxPipelineDefinition<TestPipelineInput> definition = new TaxPipelineDefinition<>(
                TestPipelineInput.class,
                (receivedInput, receivedRegistry) -> {
                    assertEquals(input, receivedInput);
                    assertEquals(registry, receivedRegistry);
                    return expectedPipeline;
                });

        TaxPipeline pipeline = definition.createPipeline(input, registry);

        assertEquals(expectedPipeline, pipeline);
    }

    @Test(expected = IllegalArgumentException.class)
    public void createPipeline_rejectsInputForAnotherPipelineType() throws Exception {
        TaxPipelineDefinition<TestPipelineInput> definition = new TaxPipelineDefinition<>(
                TestPipelineInput.class,
                (input, registry) -> request -> null);

        definition.createPipeline(new OtherPipelineInput(), new Registry());
    }

    private static final class TestPipelineInput implements TaxPipelineInput {
    }

    private static final class OtherPipelineInput implements TaxPipelineInput {
    }
}
