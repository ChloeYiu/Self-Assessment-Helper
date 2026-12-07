package com.helper.pipeline.foreignsavings.citi;

import com.helper.ingestion.transaction.citi.CitiSavingsExtractor;
import com.helper.ingestion.transaction.citi.CitiStatementMappingResult;
import java.util.Objects;

/** Packages extracted Citi savings rows and local issues as one Citi source result. */
public final class CitiStatementImporter {
    private final CitiSavingsExtractor savingsExtractor;

    /** Creates the importer with the Citi savings-interest extractor. */
    public CitiStatementImporter() {
        this(new CitiSavingsExtractor());
    }

    CitiStatementImporter(CitiSavingsExtractor savingsExtractor) {
        this.savingsExtractor = Objects.requireNonNull(savingsExtractor, "savingsExtractor");
    }

    /**
     * Packages extracted Citi savings rows and mapper issues without applying tax-year or FX
     * logic.
     */
    public CitiForeignSavingsSourceResult importSource(CitiStatementMappingResult mappingResult) {
        CitiStatementMappingResult result = Objects.requireNonNull(mappingResult, "mappingResult");
        return new CitiForeignSavingsSourceResult(
                savingsExtractor.extract(result.transactionTables()),
                result.issues());
    }
}
