package com.helper.calculations;

import com.helper.config.TaxYear;
import com.helper.pipeline.TaxPipelineInput;
import com.helper.pipeline.TaxPipelineType;
import com.helper.pipeline.foreignbank.ForeignBankSourceType;
import com.helper.pipeline.foreignbank.ForeignBankPipelineInput;
import com.helper.pipeline.foreignbank.citi.CitiForeignBankSourceInput;
import com.helper.pipeline.foreignbank.hsbchk.HsbcHkForeignBankSourceInput;
import com.helper.pipeline.managedinvestment.ManagedInvestmentPipelineInput;
import com.helper.pipeline.managedinvestment.ManagedInvestmentSourceType;
import com.helper.pipeline.managedinvestment.jpmpi.JpmpiSourceInput;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentPipelineInput;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentSourceType;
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
    private static final Path DEFAULT_HSBC_HK_STATEMENT_DIRECTORY = Path.of("files/hsbchk");

    public TaxCalculationRequest {
        taxYear = Objects.requireNonNull(taxYear, "taxYear");
        pipelineInputs = Map.copyOf(Objects.requireNonNull(pipelineInputs, "pipelineInputs"));
        if (pipelineInputs.isEmpty()) {
            throw new IllegalArgumentException("pipelineInputs must not be empty");
        }
    }

    /** Creates the local starter request from the default IBKR, JPMPI, Citi, and HSBC HK files. */
    public static TaxCalculationRequest defaultFor(TaxYear taxYear) throws IOException {
        Objects.requireNonNull(taxYear, "taxYear");
        return new TaxCalculationRequest(
                taxYear,
                Map.of(
                        TaxPipelineType.SELF_DIRECTED_INVESTMENT,
                        new SelfDirectedInvestmentPipelineInput(
                                List.of(),
                                Map.of(
                                        SelfDirectedInvestmentSourceType.IBKR,
                                        new IbkrImportInput(
                                                null,
                                                taxYear.getStartDate().minusMonths(6),
                                                taxYear.getEndDate().plusMonths(1)))),
                        TaxPipelineType.MANAGED_INVESTMENT,
                        new ManagedInvestmentPipelineInput(Map.of(
                                ManagedInvestmentSourceType.JPMPI,
                                new JpmpiSourceInput(List.of(new Pdf(DEFAULT_JPMPI_TAX_PACK_PATH))))),
                        TaxPipelineType.FOREIGN_BANK,
                        new ForeignBankPipelineInput(Map.of(
                                ForeignBankSourceType.CITI,
                                new CitiForeignBankSourceInput(defaultStatements(DEFAULT_CITI_STATEMENT_DIRECTORY)),
                                ForeignBankSourceType.HSBC_HK,
                                new HsbcHkForeignBankSourceInput(
                                        defaultStatements(DEFAULT_HSBC_HK_STATEMENT_DIRECTORY))))));
    }

    private static List<Pdf> defaultStatements(Path directory) throws IOException {
        try (var paths = Files.list(directory)) {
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
