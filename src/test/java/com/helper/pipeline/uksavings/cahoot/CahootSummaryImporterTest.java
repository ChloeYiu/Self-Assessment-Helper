package com.helper.pipeline.uksavings.cahoot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helper.ingestion.taxstatement.cahoot.CahootSummaryMapper;
import java.math.BigDecimal;
import org.junit.Test;

public class CahootSummaryImporterTest {
    @Test
    public void importSummary_extractsAndMapsSelectedPdf() throws Exception {
        CahootSourceResult result = new CahootSummaryImporter(new CahootSummaryMapper())
                .importSummary(new CahootSourceInput(CahootTestDocuments.summaryPdf()));

        assertEquals(2025, result.taxYear().getStartYear());
        assertEquals(2, result.accountInterest().size());
        assertEquals(new BigDecimal("0.00"), result.accountInterest().get(0).grossInterestGbp());
        assertEquals(new BigDecimal("12.34"), result.accountInterest().get(1).grossInterestGbp());
        assertTrue(result.issues().isEmpty());
    }
}
