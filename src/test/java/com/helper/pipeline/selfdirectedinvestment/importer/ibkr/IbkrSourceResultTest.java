package com.helper.pipeline.selfdirectedinvestment.importer.ibkr;
import com.helper.pipeline.selfdirectedinvestment.importer.SelfDirectedInvestmentSourceResult;


import static org.junit.Assert.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.junit.Test;

public class IbkrSourceResultTest {
    @Test
    public void constructor_rejectsAnInvertedRequestedDateRange() {
        LocalDate startDate = LocalDate.of(2025, 4, 6);
        LocalDate endDate = LocalDate.of(2025, 4, 5);

        try {
            new IbkrSourceResult(
                    List.of(), List.of(), List.of(), startDate, endDate, List.of());
        } catch (IllegalArgumentException exception) {
            assertEquals("requestedEndDate must not be before requestedStartDate", exception.getMessage());
            return;
        }
        throw new AssertionError("Expected an inverted date range to be rejected");
    }
}
