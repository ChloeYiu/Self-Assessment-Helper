package com.helper.ingestion.transaction.citi;

import static org.junit.Assert.assertEquals;

import com.helper.util.table.TabularRow;
import com.helper.util.table.TabularTable;
import java.util.List;
import org.junit.Test;

public class CitiSavingsExtractorTest {
    @Test
    public void extract_returnsDatedCurrencyAwareInterestBoosterRows() throws Exception {
        CitiStatementMappingResult mappingResult = new CitiStatementMapper().mapPdf(
                CitiTestPdfs.interestBoosterPdf());

        TabularTable interestTable = new CitiSavingsExtractor()
                .extract(mappingResult.transactionTables())
                .getTable();

        assertEquals(2, interestTable.getRows().size());
        assertInterestRow(interestTable.getRows().get(0), "2025-09-30", "0.04", "HKD", "INTEREST_BOOSTER");
        assertInterestRow(interestTable.getRows().get(1), "2025-10-02", "0.02", "HKD", "INTEREST_BOOSTER");
    }

    @Test
    public void extract_usesMatchedInterestBoosterTransferDateForTimeDepositInterest() throws Exception {
        CitiStatementMappingResult mappingResult = new CitiStatementMapper().mapPdf(
                CitiTestPdfs.interestBoosterAndTimeDepositPdf());

        TabularTable interestTable = new CitiSavingsExtractor()
                .extract(mappingResult.transactionTables())
                .getTable();

        assertEquals(3, interestTable.getRows().size());
        assertInterestRow(interestTable.getRows().get(2), "2025-10-02", "4743.71", "HKD", "FIXED_DEPOSIT");
    }

    private static void assertInterestRow(
            TabularRow row,
            String creditDate,
            String amount,
            String currencyCode,
            String interestType
    ) {
        assertEquals(creditDate, row.getText(CitiNames.SavingsInterestColumns.CREDIT_DATE));
        assertEquals(amount, row.getText(CitiNames.SavingsInterestColumns.AMOUNT));
        assertEquals(currencyCode, row.getText(CitiNames.SavingsInterestColumns.CURRENCY_CODE));
        assertEquals(interestType, row.getText(CitiNames.SavingsInterestColumns.INTEREST_TYPE));
    }
}
