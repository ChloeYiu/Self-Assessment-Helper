package com.helper.ingestion.transaction.citi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helper.config.CurrencyCode;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.util.pdf.Pdf;
import com.helper.util.table.TabularTable;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

public class CitiStatementMapperTest {
    @Test
    public void mapPdf_mapsInterestBoosterTableWithOriginalHeadingsAndAccountReference() throws Exception {
        CitiStatementMappingResult result = new CitiStatementMapper().mapPdf(
                CitiTestPdfs.interestBoosterPdf());

        assertEquals(1, result.transactionTables().size());

        CitiTransactionTable transactionTable = result.transactionTables().get(0);
        TabularTable table = transactionTable.getTable();
        assertEquals("51948230", transactionTable.getAccountReference());
        assertEquals(CurrencyCode.HKD, transactionTable.getCurrencyCode().orElseThrow());
        assertEquals("citi-interest-booster.pdf", transactionTable.getSourcePdf().getFileName());
        assertEquals(CitiNames.Tables.INTEREST_BOOSTER, table.getName().orElseThrow());
        assertEquals(CitiNames.InterestBoosterColumns.ALL, table.getColumns().stream()
                .map(column -> column.getName().orElseThrow())
                .toList());
        assertEquals(2, table.getRows().size());
        assertEquals("09/30/25", table.getRows().get(0)
                .getText(CitiNames.InterestBoosterColumns.TRANSACTION_DATE));
        assertEquals("Interest Credit (SEP)", table.getRows().get(0)
                .getText(CitiNames.InterestBoosterColumns.DESCRIPTION));
        assertEquals("0.04", table.getRows().get(0)
                .getText(CitiNames.InterestBoosterColumns.DEPOSIT));
        assertEquals("95.97", table.getRows().get(0)
                .getText(CitiNames.InterestBoosterColumns.BALANCE));
    }

    @Test
    public void mapPdf_mapsTimeDepositTableWithLiteralInterestColumn() throws Exception {
        CitiStatementMappingResult result = new CitiStatementMapper().mapPdf(
                CitiTestPdfs.interestBoosterAndTimeDepositPdf());

        assertEquals(2, result.transactionTables().size());

        CitiTransactionTable transactionTable = result.transactionTables().get(1);
        TabularTable table = transactionTable.getTable();
        assertEquals("94570760", transactionTable.getAccountReference());
        assertEquals(CitiNames.Tables.TIME_DEPOSIT, table.getName().orElseThrow());
        assertEquals("HKD", table.getRows().get(0)
                .getText(CitiNames.TimeDepositColumns.CURRENCY));
        assertEquals("000002", table.getRows().get(0)
                .getText(CitiNames.TimeDepositColumns.DEPOSIT_NUMBER));
        assertEquals("4,743.71", table.getRows().get(0)
                .getText(CitiNames.TimeDepositColumns.INTEREST));
        assertEquals("Normal Redemption", table.getRows().get(0)
                .getText(CitiNames.TimeDepositColumns.REMARKS));
    }

    @Test
    public void mapPdf_reportsErrorForUnreadablePdf() {
        CitiStatementMappingResult result = new CitiStatementMapper().mapPdf(
                new Pdf("not-a-pdf".getBytes(StandardCharsets.UTF_8), "broken.pdf"));

        assertTrue(result.transactionTables().isEmpty());
        assertEquals(1, result.issues().size());
        Issue issue = result.issues().get(0);
        assertEquals(CitiIssueCode.STATEMENT_UNREADABLE, issue.getCode());
        assertEquals(IssueSeverity.ERROR, issue.getSeverity());
        assertEquals("broken.pdf", issue.getAttributes().get("fileName"));
    }

    @Test
    public void mapPdf_reportsErrorForUnsupportedTransactionActivitiesTable() throws Exception {
        CitiStatementMappingResult result = new CitiStatementMapper().mapPdf(
                CitiTestPdfs.unsupportedTransactionTablePdf());

        assertTrue(result.transactionTables().isEmpty());
        assertEquals(1, result.issues().size());
        assertEquals(CitiIssueCode.TRANSACTION_TABLE_UNRECOGNIZED, result.issues().get(0).getCode());
        assertEquals(IssueSeverity.ERROR, result.issues().get(0).getSeverity());
        assertEquals("unsupported-citi-table.pdf", result.issues().get(0).getAttributes().get("fileName"));
    }
}
