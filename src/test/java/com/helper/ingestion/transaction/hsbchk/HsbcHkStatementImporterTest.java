package com.helper.ingestion.transaction.hsbchk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helper.issue.IssueSeverity;
import com.helper.pipeline.foreignbank.hsbchk.HsbcHkSourceResult;
import com.helper.pipeline.foreignbank.hsbchk.HsbcHkStatementImporter;
import com.helper.util.pdf.Pdf;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class HsbcHkStatementImporterTest {
    @Test
    public void importSource_retainsMapperIssueWhenNoFactsCanBeExtracted() {
        HsbcHkStatementMappingResult mapped = new HsbcHkStatementMapper().mapPdf(
                new Pdf("not-a-pdf".getBytes(StandardCharsets.UTF_8), "broken.pdf"));

        HsbcHkSourceResult result = new HsbcHkStatementImporter().importSource(mapped);

        assertTrue(result.interestCredits().isEmpty());
        assertTrue(result.timeDepositRows().isEmpty());
        assertEquals(1, result.issues().size());
        assertEquals(HsbcHkIssueCode.STATEMENT_UNREADABLE, result.issues().get(0).getCode());
        assertEquals(IssueSeverity.ERROR, result.issues().get(0).getSeverity());
    }

    @Test
    public void importSource_packagesInterestAndRetainsTimeDepositRows() throws Exception {
        HsbcHkStatementMappingResult interest = new HsbcHkStatementMapper().mapPdf(
                HsbcHkTestPdfs.hkdSavingsPdf());
        HsbcHkStatementMappingResult deposit = new HsbcHkStatementMapper().mapPdf(
                HsbcHkTestPdfs.statementPdf("hsbc-time-deposit.pdf", true));

        HsbcHkSourceResult interestResult = new HsbcHkStatementImporter().importSource(interest);
        HsbcHkSourceResult depositResult = new HsbcHkStatementImporter().importSource(deposit);

        assertEquals(1, interestResult.interestCredits().size());
        assertTrue(interestResult.timeDepositRows().isEmpty());
        assertTrue(depositResult.interestCredits().isEmpty());
        assertEquals("0001", depositResult.timeDepositRows().get(0)
                .getText(HsbcHkNames.TimeDepositColumns.DEPOSIT_NUMBER));
    }
}
