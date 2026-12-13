package com.helper.pipeline;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TaxPipelineCatalogTest {
    @Test
    public void defaultCatalog_registersEveryImplementedTopLevelPipeline() {
        TaxPipelineCatalog catalog = TaxPipelineCatalog.defaultCatalog();

        assertTrue(catalog.getPipelineTypes().contains(TaxPipelineType.SELF_DIRECTED_INVESTMENT));
        assertTrue(catalog.getPipelineTypes().contains(TaxPipelineType.MANAGED_INVESTMENT));
        assertTrue(catalog.getPipelineTypes().contains(TaxPipelineType.FOREIGN_SAVINGS));
    }

    @Test
    public void getDefinition_returnsRegisteredDefinition() {
        TaxPipelineDefinition<TestPipelineInput> definition = new TaxPipelineDefinition<>(
                TestPipelineInput.class,
                (input, registry) -> request -> null);
        TaxPipelineCatalog catalog = new TaxPipelineCatalog(
                java.util.Map.of(TaxPipelineType.UK_SAVINGS, definition));

        assertSame(definition, catalog.getDefinition(TaxPipelineType.UK_SAVINGS));
    }

    @Test(expected = IllegalArgumentException.class)
    public void getDefinition_rejectsUnregisteredPipelineType() {
        new TaxPipelineCatalog(java.util.Map.of()).getDefinition(TaxPipelineType.UK_SAVINGS);
    }

    private static final class TestPipelineInput implements TaxPipelineInput {
    }
}
