package com.helper.calculations;

import com.helper.config.TaxYear;
import com.helper.income.IncomeResult;
import com.helper.issue.Issue;
import com.helper.pipeline.TaxPipelineInput;
import com.helper.pipeline.TaxPipelineType;
import com.helper.pipeline.foreignbank.ForeignBankPipelineInput;
import com.helper.pipeline.foreignbank.ForeignBankSourceType;
import com.helper.pipeline.foreignbank.citi.CitiForeignBankSourceInput;
import com.helper.pipeline.foreignbank.hsbchk.HsbcHkForeignBankSourceInput;
import com.helper.pipeline.managedinvestment.ManagedInvestmentPipelineInput;
import com.helper.pipeline.managedinvestment.ManagedInvestmentSourceType;
import com.helper.pipeline.managedinvestment.jpmpi.JpmpiSourceInput;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentPipelineInput;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentSourceType;
import com.helper.pipeline.selfdirectedinvestment.importer.ibkr.IbkrImportInput;
import com.helper.pipeline.uksavings.UkSavingsPipelineInput;
import com.helper.pipeline.uksavings.UkSavingsSourceType;
import com.helper.pipeline.uksavings.cahoot.CahootSourceInput;
import com.helper.util.pdf.Pdf;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Manual local flow for running the current top-level pipelines through {@link TaxCalculator}. */
public class TaxCalculatorFlow {
    private static final Path IBKR_CONFIG_PATH = Path.of("config/ibkr-flex.properties");
    private static final Path JPMPI_TAX_PACK_PATH = Path.of("files/jpmci/tax-pack.pdf");
    private static final Path CITI_STATEMENT_DIRECTORY = Path.of("files/citi");
    private static final Path HSBC_HK_STATEMENT_DIRECTORY = Path.of("files/hsbchk");
    private static final Path CAHOOT_SUMMARY_PATH = Path.of(
            "files/cahoot/SCC_COMUNICADOS_ED_B27B94F874314D6D82E1C9E6BC2E1.pdf");

    public static void main(String[] args) throws Exception {
        TaxYear taxYear = parseTaxYear(args);
        TaxCalculationResult result = new TaxCalculator(createRequest(taxYear)).run();
        printResult(result);
    }

    private static TaxCalculationRequest createRequest(TaxYear taxYear) throws IOException {
        Map<TaxPipelineType, TaxPipelineInput> pipelineInputs = new EnumMap<>(TaxPipelineType.class);
        pipelineInputs.put(TaxPipelineType.SELF_DIRECTED_INVESTMENT,
                new SelfDirectedInvestmentPipelineInput(
                        List.of(),
                        Map.of(SelfDirectedInvestmentSourceType.IBKR,
                                new IbkrImportInput(
                                        IBKR_CONFIG_PATH,
                                        taxYear.getStartDate().minusMonths(6),
                                        taxYear.getEndDate().plusMonths(1)))));
        pipelineInputs.put(TaxPipelineType.MANAGED_INVESTMENT,
                new ManagedInvestmentPipelineInput(Map.of(
                        ManagedInvestmentSourceType.JPMPI,
                        new JpmpiSourceInput(List.of(new Pdf(JPMPI_TAX_PACK_PATH))))));
        pipelineInputs.put(TaxPipelineType.FOREIGN_BANK,
                new ForeignBankPipelineInput(Map.of(
                        ForeignBankSourceType.CITI,
                        new CitiForeignBankSourceInput(statementsIn(CITI_STATEMENT_DIRECTORY)),
                        ForeignBankSourceType.HSBC_HK,
                        new HsbcHkForeignBankSourceInput(statementsIn(HSBC_HK_STATEMENT_DIRECTORY)))));
        if (taxYear.getStartYear() == 2025) {
            pipelineInputs.put(TaxPipelineType.UK_SAVINGS,
                    new UkSavingsPipelineInput(Map.of(
                            UkSavingsSourceType.CAHOOT,
                            new CahootSourceInput(new Pdf(CAHOOT_SUMMARY_PATH)))));
        }
        return new TaxCalculationRequest(taxYear, pipelineInputs);
    }

    private static List<Pdf> statementsIn(Path directory) throws IOException {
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

    private static TaxYear parseTaxYear(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Usage: TaxCalculatorFlow <tax-year-start-year>");
        }
        return TaxYear.of(Integer.parseInt(args[0]));
    }

    private static void printResult(TaxCalculationResult result) {
        System.out.println("taxYear=" + result.getTaxYear().getStartYear()
                + "/" + (result.getTaxYear().getStartYear() + 1));
        for (IncomeResult incomeResult : result.getIncomeResults().values()) {
            System.out.println("incomeType=" + incomeResult.getIncomeType()
                    + " grossIncome=" + incomeResult.getGrossIncome()
                    + " adjustedIncome=" + incomeResult.getAdjustedIncome()
                    + " artifacts=" + incomeResult.getArtifacts().size());
        }
        System.out.println("issues=" + result.getIssues().size());
        for (Issue issue : result.getIssues()) {
            System.out.println("issue=" + issue.getCode()
                    + " severity=" + issue.getSeverity()
                    + " source=" + issue.getSource()
                    + " attributes=" + issue.getAttributes());
        }
    }
}
