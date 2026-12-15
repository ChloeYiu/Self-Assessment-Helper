package com.helper.pipeline.selfdirectedinvestment.importer.ibkr;

import com.helper.income.implementation.Security;
import com.helper.income.implementation.Trade;
import com.helper.issue.Issue;
import com.helper.pipeline.selfdirectedinvestment.importer.Position;
import com.helper.pipeline.selfdirectedinvestment.importer.SelfDirectedInvestmentSourceResult;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Normalized IBKR securities, trades, positions, coverage, and non-fatal issues. */
public record IbkrSourceResult(
        List<Security> securities,
        List<Trade> trades,
        List<Position> positions,
        LocalDate requestedStartDate,
        LocalDate requestedEndDate,
        List<Issue> issues
) implements SelfDirectedInvestmentSourceResult {
    public IbkrSourceResult {
        securities = List.copyOf(Objects.requireNonNull(securities, "securities"));
        trades = List.copyOf(Objects.requireNonNull(trades, "trades"));
        positions = List.copyOf(Objects.requireNonNull(positions, "positions"));
        requestedStartDate = Objects.requireNonNull(requestedStartDate, "requestedStartDate");
        requestedEndDate = Objects.requireNonNull(requestedEndDate, "requestedEndDate");
        issues = List.copyOf(Objects.requireNonNull(issues, "issues"));
        if (requestedEndDate.isBefore(requestedStartDate)) {
            throw new IllegalArgumentException("requestedEndDate must not be before requestedStartDate");
        }
    }
}
