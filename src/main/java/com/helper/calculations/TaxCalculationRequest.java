package com.helper.calculations;

import com.helper.config.TaxYear;
import com.helper.pipeline.TaxPipelineInput;
import com.helper.pipeline.TaxPipelineType;
import com.helper.pipeline.foreignsavings.ForeignSavingsSource;
import com.helper.pipeline.foreignsavings.ForeignSavingsPipelineInput;
import com.helper.pipeline.foreignsavings.citi.CitiForeignSavingsSourceInput;
import com.helper.pipeline.managedinvestment.ManagedInvestmentPipelineInput;
import com.helper.pipeline.managedinvestment.ManagedInvestmentSource;
import com.helper.pipeline.managedinvestment.jpmpi.JpmpiSourceInput;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentPipelineInput;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentSource;
import com.helper.pipeline.selfdirectedinvestment.importer.ibkr.IbkrImportInput;
import com.helper.util.pdf.Pdf;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** User-supplied tax year and selected top-level pipeline inputs for one calculation run. */
public record TaxCalculationRequest(
        TaxYear taxYear,
        Map<TaxPipelineType, TaxPipelineInput> pipelineInputs
) {
    private static final Path DEFAULT_JPMPI_TAX_PACK_PATH = Path.of("files/jpmci/tax-pack.pdf");
    private static final Path DEFAULT_CITI_STATEMENT_DIRECTORY = Path.of("files/citi");

    public TaxCalculationRequest {
        taxYear = Objects.requireNonNull(taxYear, "taxYear");
        pipelineInputs = Map.copyOf(Objects.requireNonNull(pipelineInputs, "pipelineInputs"));
        if (pipelineInputs.isEmpty()) {
            throw new IllegalArgumentException("pipelineInputs must not be empty");
        }
    }

    /** Creates the local starter request from the default IBKR, JPMPI, and Citi files. */
    public static TaxCalculationRequest defaultFor(TaxYear taxYear) throws IOException {
        Objects.requireNonNull(taxYear, "taxYear");
        return new TaxCalculationRequest(
                taxYear,
                Map.of(
                        TaxPipelineType.SELF_DIRECTED_INVESTMENT,
                        new SelfDirectedInvestmentPipelineInput(
                                List.of(),
                                Map.of(
                                        SelfDirectedInvestmentSource.IBKR,
                                        new IbkrImportInput(
                                                null,
                                                taxYear.getStartDate().minusMonths(6),
                                                taxYear.getEndDate().plusMonths(1)))),
                        TaxPipelineType.MANAGED_INVESTMENT,
                        new ManagedInvestmentPipelineInput(Map.of(
                                ManagedInvestmentSource.JPMPI,
                                new JpmpiSourceInput(List.of(new Pdf(DEFAULT_JPMPI_TAX_PACK_PATH))))),
                        TaxPipelineType.FOREIGN_SAVINGS,
                        new ForeignSavingsPipelineInput(Map.of(
                                ForeignSavingsSource.CITI,
                                new CitiForeignSavingsSourceInput(defaultCitiStatements())))));
    }

    private static List<Pdf> defaultCitiStatements() throws IOException {
        try (var paths = Files.list(DEFAULT_CITI_STATEMENT_DIRECTORY)) {
            List<Path> statementPaths = paths
                    .filter(path -> path.getFileName().toString().endsWith(".pdf"))
                    .sorted()
                    .toList();
            List<Pdf> statements = new ArrayList<>();
            for (Path statementPath : statementPaths) {
                statements.add(new Pdf(statementPath));
            }
            return statements;
        }
    }
}
