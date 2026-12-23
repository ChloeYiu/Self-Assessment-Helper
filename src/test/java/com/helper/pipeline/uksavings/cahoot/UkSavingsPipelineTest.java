package com.helper.pipeline.uksavings.cahoot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helper.calculations.TaxCalculationRequest;
import com.helper.config.TaxYear;
import com.helper.pipeline.TaxPipelineType;
import com.helper.pipeline.uksavings.UkSavingsPipeline;
import com.helper.pipeline.uksavings.UkSavingsPipelineInput;
import com.helper.pipeline.uksavings.UkSavingsPipelineResult;
import com.helper.pipeline.uksavings.UkSavingsSourceType;
import com.helper.support.registry.Registry;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.Test;

public class UkSavingsPipelineTest {
    @Test
    public void run_importsOnlyTheSelectedCahootSummary() throws Exception {
        UkSavingsPipelineInput selectedInput = new UkSavingsPipelineInput(Map.of(
                UkSavingsSourceType.CAHOOT,
                new CahootSourceInput(CahootTestDocuments.summaryPdf())));
        TaxCalculationRequest request = request(selectedInput);

        UkSavingsPipelineResult selected = new UkSavingsPipeline(selectedInput, new Registry()).run(request);
        UkSavingsPipelineResult unselected = new UkSavingsPipeline(
                new UkSavingsPipelineInput(Map.of()), new Registry()).run(request);

        assertEquals(new BigDecimal("12.34"), selected.grossInterestGbp());
        assertEquals(2, selected.accountInterest().size());
        assertTrue(selected.issues().isEmpty());
        assertEquals(BigDecimal.ZERO, unselected.grossInterestGbp());
        assertTrue(unselected.accountInterest().isEmpty());
    }

    private static TaxCalculationRequest request(UkSavingsPipelineInput input) {
        return new TaxCalculationRequest(TaxYear.of(2025), Map.of(TaxPipelineType.UK_SAVINGS, input));
    }
}
