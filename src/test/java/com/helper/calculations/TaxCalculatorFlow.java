package com.helper.calculations;

import com.helper.config.TaxYear;
import com.helper.income.IncomeResult;
import com.helper.issue.Issue;

/** Manual local flow for running the current top-level pipelines through {@link TaxCalculator}. */
public class TaxCalculatorFlow {
    public static void main(String[] args) throws Exception {
        TaxYear taxYear = parseTaxYear(args);
        TaxCalculationResult result = new TaxCalculator(TaxCalculationRequest.defaultFor(taxYear)).run();
        printResult(result);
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
