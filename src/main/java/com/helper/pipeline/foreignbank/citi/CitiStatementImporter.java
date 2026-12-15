package com.helper.pipeline.foreignbank.citi;

import com.helper.ingestion.transaction.citi.CitiInterestExtractor;
import com.helper.ingestion.transaction.citi.CitiStatementMappingResult;
import java.util.Objects;

/** Packages extracted Citi savings rows and local issues as one Citi source result. */
public final class CitiStatementImporter {
    private final CitiInterestExtractor savingsExtractor;

    /** Creates the importer with the Citi bank-interest extractor. */
    public CitiStatementImporter() {
        this(new CitiInterestExtractor());
    }

    CitiStatementImporter(CitiInterestExtractor savingsExtractor) {
        this.savingsExtractor = Objects.requireNonNull(savingsExtractor, "savingsExtractor");
    }

    /**
     * Packages extracted Citi savings rows and mapper issues without applying tax-year or FX
     * logic.
     */
    public CitiSourceResult importSource(CitiStatementMappingResult mappingResult) {
        CitiStatementMappingResult result = Objects.requireNonNull(mappingResult, "mappingResult");
        return new CitiSourceResult(
                savingsExtractor.extract(result.transactionTables()),
                result.issues());
    }
}
