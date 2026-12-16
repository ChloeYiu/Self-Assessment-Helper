package com.helper.ingestion.transaction.hsbchk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helper.issue.IssueSeverity;
import com.helper.util.pdf.Pdf;
import com.helper.util.table.TabularTable;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.junit.Test;

public class HsbcHkStatementMapperTest {
    @Test
    public void mapPdf_mapsHkdSavingsTransactionWithPrintedHeadings() throws Exception {
        HsbcHkStatementMappingResult result = new HsbcHkStatementMapper().mapPdf(HsbcHkTestPdfs.hkdSavingsPdf());

        assertTrue(result.issues().isEmpty());
        assertEquals(1, result.transactionTables().size());
        HsbcHkTransactionTable transactionTable = result.transactionTables().get(0);
        TabularTable table = transactionTable.table();
        assertEquals(HsbcHkTableLayouts.Type.HKD_SAVINGS, transactionTable.type());
        assertEquals(LocalDate.of(2025, 10, 31), transactionTable.statementDate());
        assertEquals("hsbc-hkd-savings.pdf", transactionTable.sourcePdf().getFileName());
        assertEquals(1, table.getRows().size());
        assertEquals("31 Oct", table.getRows().get(0).getText(HsbcHkNames.TransactionColumns.DATE));
        assertEquals("CREDIT INTEREST", table.getRows().get(0).getText(HsbcHkNames.TransactionColumns.DETAILS));
        assertEquals("6.47", table.getRows().get(0).getText(HsbcHkNames.TransactionColumns.DEPOSIT));
    }

    @Test
    public void mapPdf_reportsErrorForUnreadablePdf() {
        HsbcHkStatementMappingResult result = new HsbcHkStatementMapper().mapPdf(
                new Pdf("not-a-pdf".getBytes(StandardCharsets.UTF_8), "broken.pdf"));

        assertTrue(result.transactionTables().isEmpty());
        assertEquals(1, result.issues().size());
        assertEquals(HsbcHkIssueCode.STATEMENT_UNREADABLE, result.issues().get(0).getCode());
        assertEquals(IssueSeverity.ERROR, result.issues().get(0).getSeverity());
        assertEquals("broken.pdf", result.issues().get(0).getAttributes().get("fileName"));
    }

    @Test
    public void mapPdf_reportsErrorForUnsupportedSection() throws Exception {
        HsbcHkStatementMappingResult result = new HsbcHkStatementMapper().mapPdf(
                HsbcHkTestPdfs.statementPdf("unsupported-hsbc.pdf", false));

        assertTrue(result.transactionTables().isEmpty());
        assertEquals(1, result.issues().size());
        assertEquals(HsbcHkIssueCode.TRANSACTION_TABLE_UNRECOGNIZED,
                result.issues().get(0).getCode());
        assertEquals(IssueSeverity.ERROR, result.issues().get(0).getSeverity());
    }

    @Test
    public void mapPdf_mapsTimeDepositWithoutTreatingProjectedTotalAsInterest() throws Exception {
        HsbcHkStatementMappingResult result = new HsbcHkStatementMapper().mapPdf(
                HsbcHkTestPdfs.statementPdf("hsbc-time-deposit.pdf", true));

        assertTrue(result.issues().isEmpty());
        assertEquals(1, result.transactionTables().size());
        HsbcHkTransactionTable transactionTable = result.transactionTables().get(0);
        assertEquals(HsbcHkTableLayouts.Type.TIME_DEPOSIT, transactionTable.type());
        assertEquals(1, transactionTable.table().getRows().size());
        assertEquals("0001", transactionTable.table().getRows().get(0)
                .getText(HsbcHkNames.TimeDepositColumns.DEPOSIT_NUMBER));
        assertEquals("USD", transactionTable.table().getRows().get(0)
                .getText(HsbcHkNames.TimeDepositColumns.CURRENCY));
        assertEquals("133,666.47", transactionTable.table().getRows().get(0)
                .getText(HsbcHkNames.TimeDepositColumns.MATURITY_TOTAL));
    }

}
