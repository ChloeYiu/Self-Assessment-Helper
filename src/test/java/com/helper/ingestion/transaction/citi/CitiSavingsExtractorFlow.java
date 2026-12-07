package com.helper.ingestion.transaction.citi;

import com.helper.issue.Issue;
import com.helper.pipeline.foreignsavings.citi.CitiForeignSavingsSourceResult;
import com.helper.pipeline.foreignsavings.citi.CitiStatementImporter;
import com.helper.util.pdf.Pdf;
import com.helper.util.table.TabularTable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Manual local flow for inspecting Citi Interest Booster interest extraction from PDF files. */
public final class CitiSavingsExtractorFlow {
    private static final Path DEFAULT_STATEMENT_DIRECTORY = Path.of("files/citi");

    private CitiSavingsExtractorFlow() {
    }

    public static void main(String[] args) throws Exception {
        CitiStatementMapper mapper = new CitiStatementMapper();
        CitiStatementImporter importer = new CitiStatementImporter();
        List<CitiForeignSavingsSourceResult> sourceResults = new java.util.ArrayList<>();

        for (Path statementPath : statementPaths(args)) {
            sourceResults.add(importer.importSource(mapper.mapPdf(new Pdf(statementPath))));
        }

        sourceResults.forEach(CitiSavingsExtractorFlow::printResult);
    }

    private static List<Path> statementPaths(String[] args) throws Exception {
        if (args.length > 0) {
            return java.util.Arrays.stream(args).map(Path::of).toList();
        }
        try (var paths = Files.list(DEFAULT_STATEMENT_DIRECTORY)) {
            return paths.filter(path -> path.getFileName().toString().endsWith(".pdf"))
                    .sorted()
                    .toList();
        }
    }

    private static void printResult(CitiForeignSavingsSourceResult sourceResult) {
        TabularTable interestTable = sourceResult.savingsInterestTable().getTable();
        System.out.println("interestRows=" + interestTable.getRows().size());
        interestTable.getRows().forEach(row -> System.out.println("row=" + row.getCells().stream()
                .map(cell -> cell.getRawText())
                .collect(java.util.stream.Collectors.joining(", "))));
        System.out.println("issues=" + sourceResult.issues().size());
        for (Issue issue : sourceResult.issues()) {
            System.out.println("issue=" + issue.getCode() + " severity=" + issue.getSeverity());
        }
    }
}
