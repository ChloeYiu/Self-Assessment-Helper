package com.helper.pipeline.selfdirectedinvestment;

import static org.junit.Assert.assertEquals;

import com.helper.pipeline.selfdirectedinvestment.importer.ibkr.IbkrImportInput;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class SelfDirectedInvestmentPipelineInputTest {
    @Test
    public void constructor_copiesSelectedSourceInputs() {
        IbkrImportInput ibkrInput = new IbkrImportInput(
                null, LocalDate.of(2025, 4, 6), LocalDate.of(2026, 4, 5));
        Map<SelfDirectedInvestmentSourceType, SelfDirectedInvestmentSourceInput> sourceInputs =
                new LinkedHashMap<>();
        sourceInputs.put(SelfDirectedInvestmentSourceType.IBKR, ibkrInput);

        SelfDirectedInvestmentPipelineInput input = new SelfDirectedInvestmentPipelineInput(List.of(), sourceInputs);
        sourceInputs.clear();

        assertEquals(Map.of(SelfDirectedInvestmentSourceType.IBKR, ibkrInput), input.getSourceInputs());
    }
}
