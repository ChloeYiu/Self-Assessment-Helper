package com.helper.pipeline.foreignbank.hsbchk;

import com.helper.ingestion.transaction.hsbchk.HsbcHkInterestExtractor;
import com.helper.ingestion.transaction.hsbchk.HsbcHkStatementMappingResult;
import com.helper.ingestion.transaction.hsbchk.HsbcHkTableLayouts;
import com.helper.issue.Issue;
import com.helper.util.table.TabularRow;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Packages mapped HSBC savings interest and source issues. */
public final class HsbcHkStatementImporter {
    private final HsbcHkInterestExtractor interestExtractor;

    public HsbcHkStatementImporter() {
        this(new HsbcHkInterestExtractor());
    }

    HsbcHkStatementImporter(HsbcHkInterestExtractor interestExtractor) {
        this.interestExtractor = Objects.requireNonNull(interestExtractor, "interestExtractor");
    }

    /** Imports one mapped statement without tax-year filtering or FX conversion. */
    public HsbcHkSourceResult importSource(HsbcHkStatementMappingResult mappingResult) {
        Objects.requireNonNull(mappingResult, "mappingResult");
        HsbcHkInterestExtractor.ExtractionResult extracted =
                interestExtractor.extract(mappingResult.transactionTables());
        List<Issue> issues = new ArrayList<>(mappingResult.issues());
        issues.addAll(extracted.issues());
        List<TabularRow> timeDepositRows = mappingResult.transactionTables().stream()
                .filter(table -> table.type() == HsbcHkTableLayouts.Type.TIME_DEPOSIT)
                .flatMap(table -> table.table().getRows().stream()).toList();
        return new HsbcHkSourceResult(extracted.interestTable(), timeDepositRows, issues);
    }
}
