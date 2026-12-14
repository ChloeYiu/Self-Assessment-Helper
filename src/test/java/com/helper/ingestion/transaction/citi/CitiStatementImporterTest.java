package com.helper.ingestion.transaction.citi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helper.ingestion.transaction.citi.CitiIssueCode;
import com.helper.ingestion.transaction.citi.CitiStatementMapper;
import com.helper.ingestion.transaction.citi.CitiStatementMappingResult;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.pipeline.foreignsavings.citi.CitiSourceResult;
import com.helper.pipeline.foreignsavings.citi.CitiStatementImporter;
import com.helper.util.pdf.Pdf;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class CitiStatementImporterTest {
    @Test
    public void importSource_retainsMapperIssueWhenNoFactsCanBeExtracted() {
        CitiStatementMappingResult mappingResult = new CitiStatementMapper().mapPdf(
                new Pdf("not-a-pdf".getBytes(StandardCharsets.UTF_8), "broken.pdf"));

        CitiSourceResult result = new CitiStatementImporter().importSource(mappingResult);

        assertTrue(result.savingsInterestTable().getTable().getRows().isEmpty());
        assertEquals(1, result.issues().size());
        Issue issue = result.issues().get(0);
        assertEquals(CitiIssueCode.STATEMENT_UNREADABLE, issue.getCode());
        assertEquals(IssueSeverity.ERROR, issue.getSeverity());
    }

    @Test
    public void importSource_packagesExtractedInterestRows() throws Exception {
        CitiStatementMappingResult mappingResult = new CitiStatementMapper().mapPdf(
                CitiTestPdfs.interestBoosterPdf());

        CitiSourceResult result = new CitiStatementImporter().importSource(mappingResult);

        assertEquals(2, result.savingsInterestTable().getTable().getRows().size());
    }
}
