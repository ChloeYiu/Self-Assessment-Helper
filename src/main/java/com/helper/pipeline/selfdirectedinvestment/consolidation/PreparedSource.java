package com.helper.pipeline.selfdirectedinvestment.consolidation;

import com.helper.pipeline.selfdirectedinvestment.importer.SelfDirectedInvestmentSourceResult;
import com.helper.pipeline.selfdirectedinvestment.support.SecuritySupportResult;

/**
 * Pairs one provider import with the support decisions made for that import.
 */
public record PreparedSource(
        SelfDirectedInvestmentSourceResult sourceImportResult,
        SecuritySupportResult securitySupportResult
) {
}
