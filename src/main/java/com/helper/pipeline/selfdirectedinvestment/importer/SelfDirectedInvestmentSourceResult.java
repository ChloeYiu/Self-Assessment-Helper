package com.helper.pipeline.selfdirectedinvestment.importer;

import com.helper.income.implementation.Security;
import com.helper.income.implementation.Trade;
import com.helper.issue.Issue;
import java.time.LocalDate;
import java.util.List;

/** Normalized facts returned by one self-directed investment source. */
public interface SelfDirectedInvestmentSourceResult {
    List<Security> securities();

    List<Trade> trades();

    List<Position> positions();

    LocalDate requestedStartDate();

    LocalDate requestedEndDate();

    List<Issue> issues();
}
