package com.helper.pipeline.foreignbank.hsbchk;

import com.helper.issue.Issue;
import com.helper.ingestion.transaction.hsbchk.HsbcHkInterestTable;
import com.helper.pipeline.foreignbank.ForeignBankInterest;
import com.helper.pipeline.foreignbank.ForeignBankSourceResult;
import com.helper.util.table.TabularRow;
import java.util.List;
import java.util.Objects;

/** HSBC Hong Kong imported foreign-bank facts and recoverable issues for one calculation run. */
public record HsbcHkSourceResult(
        HsbcHkInterestTable interestTable,
        List<TabularRow> timeDepositRows,
        List<Issue> issues
) implements ForeignBankSourceResult {
    public HsbcHkSourceResult {
        Objects.requireNonNull(interestTable, "interestTable");
        timeDepositRows = List.copyOf(Objects.requireNonNull(timeDepositRows, "timeDepositRows"));
        issues = List.copyOf(Objects.requireNonNull(issues, "issues"));
    }

    @Override
    public List<ForeignBankInterest> interestCredits() {
        return interestTable.getInterestCredits();
    }
}
