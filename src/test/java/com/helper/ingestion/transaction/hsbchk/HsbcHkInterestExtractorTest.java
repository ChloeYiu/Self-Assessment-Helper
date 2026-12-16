package com.helper.ingestion.transaction.hsbchk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helper.pipeline.foreignbank.ForeignBankInterest;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.Test;

public class HsbcHkInterestExtractorTest {
    @Test
    public void extract_returnsDatedCurrencyAwareSavingsInterest() throws Exception {
        HsbcHkStatementMappingResult mapped = new HsbcHkStatementMapper().mapPdf(
                HsbcHkTestPdfs.hkdSavingsPdf());

        HsbcHkInterestExtractor.ExtractionResult result = new HsbcHkInterestExtractor()
                .extract(mapped.transactionTables());

        assertTrue(result.issues().isEmpty());
        assertEquals(1, result.interestTable().getTable().getRows().size());
        ForeignBankInterest credit = result.interestTable().getInterestCredits().get(0);
        assertEquals(LocalDate.of(2025, 10, 31), credit.creditDate());
        assertEquals(0, new BigDecimal("6.47").compareTo(credit.amount()));
        assertEquals("HKD", credit.currencyCode().name());
    }

    @Test
    public void extract_doesNotCountProjectedTimeDepositTotalAsInterest() throws Exception {
        HsbcHkStatementMappingResult mapped = new HsbcHkStatementMapper().mapPdf(
                HsbcHkTestPdfs.statementPdf("hsbc-time-deposit.pdf", true));

        HsbcHkInterestExtractor.ExtractionResult result = new HsbcHkInterestExtractor()
                .extract(mapped.transactionTables());

        assertTrue(result.issues().isEmpty());
        assertTrue(result.interestTable().getInterestCredits().isEmpty());
    }
}
