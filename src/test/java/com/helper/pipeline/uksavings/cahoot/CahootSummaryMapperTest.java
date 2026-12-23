package com.helper.pipeline.uksavings.cahoot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helper.ingestion.taxstatement.cahoot.CahootIssueCode;
import com.helper.ingestion.taxstatement.cahoot.CahootSummaryMapper;
import com.helper.issue.IssueSeverity;
import java.math.BigDecimal;
import java.util.List;
import org.junit.Test;

public class CahootSummaryMapperTest {
    @Test
    public void map_readsAccountAmountsIncludingZeroAndIgnoresExplanationPage() {
        CahootSourceResult result = new CahootSummaryMapper().map(CahootTestDocuments.summaryDocument());

        assertEquals(2025, result.taxYear().getStartYear());
        assertEquals(2, result.accountInterest().size());
        assertEquals("123456-12345678", result.accountInterest().get(0).accountReference());
        assertEquals(new BigDecimal("0.00"), result.accountInterest().get(0).grossInterestGbp());
        assertEquals("654321-87654321", result.accountInterest().get(1).accountReference());
        assertEquals(new BigDecimal("12.34"), result.accountInterest().get(1).grossInterestGbp());
        assertTrue(result.issues().isEmpty());
    }

    @Test
    public void map_reportsMissingGrossInterestWithoutUsingBalance() {
        CahootSourceResult result = new CahootSummaryMapper().map(CahootTestDocuments.document(List.of(
                "6 April 5 April CAHOOT NIL £500.00",
                "Sort Code 123456 Account Number 12345678")));

        assertTrue(result.accountInterest().isEmpty());
        assertEquals(1, result.issues().size());
        assertEquals(CahootIssueCode.GROSS_INTEREST_UNAVAILABLE, result.issues().get(0).getCode());
        assertEquals(IssueSeverity.ERROR, result.issues().get(0).getSeverity());
        assertEquals("1", result.issues().get(0).getAttributes().get("lineIndex"));
    }

    @Test
    public void map_reportsMissingAccountReference() {
        CahootSourceResult result = new CahootSummaryMapper().map(CahootTestDocuments.document(List.of(
                "6 April 5 April CAHOOT £7.00 NIL £500.00")));

        assertTrue(result.accountInterest().isEmpty());
        assertEquals(CahootIssueCode.ACCOUNT_REFERENCE_UNAVAILABLE, result.issues().get(0).getCode());
    }

    @Test
    public void map_reportsNoAccountRows() {
        CahootSourceResult result = new CahootSummaryMapper().map(CahootTestDocuments.document(List.of()));

        assertTrue(result.accountInterest().isEmpty());
        assertEquals(CahootIssueCode.ACCOUNT_ROWS_UNAVAILABLE, result.issues().get(0).getCode());
    }

    @Test(expected = IllegalArgumentException.class)
    public void map_rejectsMissingTaxYearHeading() {
        new CahootSummaryMapper().map(new com.helper.util.pdf.text.PdfTextDocument(List.of()));
    }
}
