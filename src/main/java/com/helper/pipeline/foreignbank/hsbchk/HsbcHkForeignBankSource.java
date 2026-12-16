package com.helper.pipeline.foreignbank.hsbchk;

import com.helper.ingestion.transaction.hsbchk.HsbcHkStatementMapper;
import com.helper.ingestion.transaction.hsbchk.HsbcHkIssueCode;
import com.helper.ingestion.transaction.hsbchk.HsbcHkNames;
import com.helper.ingestion.transaction.hsbchk.HsbcHkInterestTable;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.pipeline.foreignbank.ForeignBankInterest;
import com.helper.pipeline.foreignbank.ForeignBankSourceResult;
import com.helper.pipeline.source.Source;
import com.helper.util.table.TabularRow;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Imports every selected HSBC Hong Kong statement. */
public final class HsbcHkForeignBankSource implements Source<ForeignBankSourceResult> {
    private final HsbcHkForeignBankSourceInput input;
    private final HsbcHkStatementMapper mapper;
    private final HsbcHkStatementImporter importer;

    public HsbcHkForeignBankSource(HsbcHkForeignBankSourceInput input,
            HsbcHkStatementMapper mapper, HsbcHkStatementImporter importer) {
        this.input = Objects.requireNonNull(input, "input");
        this.mapper = Objects.requireNonNull(mapper, "mapper");
        this.importer = Objects.requireNonNull(importer, "importer");
    }

    @Override
    public List<ForeignBankSourceResult> runImport() {
        List<ForeignBankInterest> interestCredits = new ArrayList<>();
        List<Issue> issues = new ArrayList<>();
        Map<List<String>, TabularRow> depositsByKey = new LinkedHashMap<>();
        for (var pdf : input.pdfs()) {
            HsbcHkSourceResult result = importer.importSource(mapper.mapPdf(pdf));
            interestCredits.addAll(result.interestCredits());
            issues.addAll(result.issues());
            for (TabularRow row : result.timeDepositRows()) {
                try {
                    List<String> key = List.of(
                            row.getText(HsbcHkNames.TimeDepositColumns.DEPOSIT_NUMBER),
                            row.getText(HsbcHkNames.TimeDepositColumns.CURRENCY),
                            row.getText(HsbcHkNames.TimeDepositColumns.START_DATE));
                    TabularRow previous = depositsByKey.putIfAbsent(key, row);
                    if (previous != null && !sameDepositTerms(previous, row)) {
                        issues.add(new Issue(HsbcHkIssueCode.CONFLICTING_TIME_DEPOSIT,
                                IssueSeverity.ERROR, "hsbc-hk-source",
                                Map.of("depositNumber", key.get(0), "currency", key.get(1),
                                        "startDate", key.get(2))));
                    }
                } catch (IllegalArgumentException exception) {
                    issues.add(new Issue(HsbcHkIssueCode.TIME_DEPOSIT_UNRESOLVED,
                            IssueSeverity.ERROR, "hsbc-hk-source",
                            Map.of("reason", exception.getMessage())));
                }
            }
        }
        return List.of(new HsbcHkSourceResult(HsbcHkInterestTable.fromCredits(interestCredits),
                List.copyOf(depositsByKey.values()), issues));
    }

    private static boolean sameDepositTerms(TabularRow first, TabularRow second) {
        return HsbcHkNames.TimeDepositColumns.ALL.stream()
                .allMatch(column -> first.getText(column).equals(second.getText(column)));
    }
}
