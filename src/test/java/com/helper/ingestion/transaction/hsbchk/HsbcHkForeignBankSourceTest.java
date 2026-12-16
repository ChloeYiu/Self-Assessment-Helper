package com.helper.ingestion.transaction.hsbchk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helper.pipeline.foreignbank.hsbchk.HsbcHkForeignBankSource;
import com.helper.pipeline.foreignbank.hsbchk.HsbcHkForeignBankSourceInput;
import com.helper.pipeline.foreignbank.hsbchk.HsbcHkSourceResult;
import com.helper.pipeline.foreignbank.hsbchk.HsbcHkStatementImporter;
import java.util.List;
import org.junit.Test;

public class HsbcHkForeignBankSourceTest {
    @Test
    public void runImport_keepsOneDepositRepeatedAcrossStatements() throws Exception {
        HsbcHkSourceResult result = (HsbcHkSourceResult) new HsbcHkForeignBankSource(
                new HsbcHkForeignBankSourceInput(List.of(
                        HsbcHkTestPdfs.statementPdf("month-one.pdf", true),
                        HsbcHkTestPdfs.statementPdf("month-two.pdf", true))),
                new HsbcHkStatementMapper(), new HsbcHkStatementImporter())
                .runImport().get(0);

        assertEquals(result.issues().stream().map(issue -> issue.getAttributes().toString()).toList().toString(), 1, result.timeDepositRows().size());
        assertTrue(result.interestCredits().isEmpty());
        assertTrue(result.issues().isEmpty());
    }

    @Test
    public void runImport_reportsConflictingTermsForTheSameDeposit() throws Exception {
        HsbcHkSourceResult result = (HsbcHkSourceResult) new HsbcHkForeignBankSource(
                new HsbcHkForeignBankSourceInput(List.of(
                        HsbcHkTestPdfs.statementPdf("month-one.pdf", true),
                        HsbcHkTestPdfs.statementPdf("month-two.pdf", true, "133,700.00"))),
                new HsbcHkStatementMapper(), new HsbcHkStatementImporter())
                .runImport().get(0);

        assertEquals(result.issues().stream().map(issue -> issue.getAttributes().toString()).toList().toString(), 1, result.timeDepositRows().size());
        assertEquals("133,666.47", result.timeDepositRows().get(0)
                .getText(HsbcHkNames.TimeDepositColumns.MATURITY_TOTAL));
        assertEquals(1, result.issues().size());
        assertEquals(HsbcHkIssueCode.CONFLICTING_TIME_DEPOSIT, result.issues().get(0).getCode());
    }
}
