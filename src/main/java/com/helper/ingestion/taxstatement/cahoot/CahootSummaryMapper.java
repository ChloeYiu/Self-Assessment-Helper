package com.helper.ingestion.taxstatement.cahoot;

import com.helper.config.TaxYear;
import com.helper.issue.Issue;
import com.helper.issue.IssueSeverity;
import com.helper.pipeline.uksavings.UkSavingsAccountInterest;
import com.helper.pipeline.uksavings.cahoot.CahootSourceResult;
import com.helper.util.pdf.text.PdfTextDocument;
import com.helper.util.pdf.text.PdfTextLine;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Maps ordered Cahoot summary text to account-level UK savings facts. */
public final class CahootSummaryMapper {
    private static final String ISSUE_SOURCE = "cahoot-summary";
    private static final Pattern TAX_YEAR = Pattern.compile(
            "Your account summary for 6 April (\\d{4}) to 5 April (\\d{4})");
    private static final Pattern GROSS_INTEREST = Pattern.compile(
            "£([0-9,]+\\.[0-9]{2})\\s+(?:NIL|£[0-9,]+\\.[0-9]{2})\\s+£[0-9,]+\\.[0-9]{2}");
    private static final Pattern SORT_CODE = Pattern.compile("\\b[0-9]{6}\\b");
    private static final Pattern ACCOUNT_NUMBER = Pattern.compile("\\b[0-9]{8}\\b");

    public CahootSourceResult map(PdfTextDocument document) {
        PdfTextDocument source = Objects.requireNonNull(document, "document");
        List<PdfTextLine> pageOne = source.getLines().stream()
                .filter(line -> line.getLocation()
                        .map(location -> location.getPageNumber() == 1)
                        .orElse(true))
                .toList();
        TaxYear taxYear = findTaxYear(pageOne);
        List<UkSavingsAccountInterest> accounts = new ArrayList<>();
        List<Issue> issues = new ArrayList<>();
        int accountRows = 0;

        for (int index = 0; index < pageOne.size(); index++) {
            String row = pageOne.get(index).getText();
            if (!isAccountRow(row)) {
                continue;
            }
            accountRows++;
            Matcher amount = GROSS_INTEREST.matcher(row);
            if (!amount.find()) {
                issues.add(issue(CahootIssueCode.GROSS_INTEREST_UNAVAILABLE, index));
                continue;
            }
            String accountReference = findAccountReference(pageOne, index + 1);
            if (accountReference == null) {
                issues.add(issue(CahootIssueCode.ACCOUNT_REFERENCE_UNAVAILABLE, index));
                continue;
            }
            accounts.add(new UkSavingsAccountInterest(
                    accountReference,
                    new BigDecimal(amount.group(1).replace(",", ""))));
        }
        if (accountRows == 0) {
            issues.add(issue(CahootIssueCode.ACCOUNT_ROWS_UNAVAILABLE, -1));
        }
        return new CahootSourceResult(taxYear, List.copyOf(accounts), List.copyOf(issues));
    }

    private static TaxYear findTaxYear(List<PdfTextLine> lines) {
        for (PdfTextLine line : lines) {
            Matcher match = TAX_YEAR.matcher(line.getText());
            if (match.find()) {
                int startYear = Integer.parseInt(match.group(1));
                if (Integer.parseInt(match.group(2)) == startYear + 1) {
                    return TaxYear.of(startYear);
                }
            }
        }
        throw new IllegalArgumentException("Cahoot account summary has no valid tax-year heading");
    }

    private static boolean isAccountRow(String line) {
        return line.contains(" CAHOOT ") && line.matches(".*\\b[0-9]{1,2} [A-Za-z]+\\s+[0-9]{1,2} [A-Za-z]+.*");
    }

    private static String findAccountReference(List<PdfTextLine> lines, int startIndex) {
        String sortCode = null;
        for (int index = startIndex; index < lines.size(); index++) {
            String line = lines.get(index).getText();
            if (isAccountRow(line) || line.startsWith("Current account interest rates")) {
                break;
            }
            Matcher sortCodeMatch = SORT_CODE.matcher(line);
            if (sortCode == null && sortCodeMatch.find()) {
                sortCode = sortCodeMatch.group();
            }
            Matcher accountMatch = ACCOUNT_NUMBER.matcher(line);
            if (sortCode != null && accountMatch.find()) {
                return sortCode + "-" + accountMatch.group();
            }
        }
        return null;
    }

    private static Issue issue(CahootIssueCode code, int rowIndex) {
        return new Issue(code, IssueSeverity.ERROR, ISSUE_SOURCE,
                Map.of("page", "1", "lineIndex", Integer.toString(rowIndex)));
    }
}
