package com.helper.ingestion.transaction.citi;

import com.helper.issue.Issue;
import com.helper.util.pdf.Pdf;
import com.helper.util.table.TabularTable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Manual local flow for inspecting Citi statement mapping from selected PDF files. */
public final class CitiStatementMapperFlow {
    private static final Path DEFAULT_STATEMENT_DIRECTORY = Path.of("files/citi");

    private CitiStatementMapperFlow() {
    }

    public static void main(String[] args) throws Exception {
        List<Path> statementPaths = statementPaths(args);
        CitiStatementMapper mapper = new CitiStatementMapper();

        for (Path statementPath : statementPaths) {
            printResult(statementPath, mapper.mapPdf(new Pdf(statementPath)));
        }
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

    private static void printResult(Path statementPath, CitiStatementMappingResult result) {
        System.out.println("file=" + statementPath.getFileName());
        System.out.println("tables=" + result.transactionTables().size());
        for (CitiTransactionTable transactionTable : result.transactionTables()) {
            TabularTable table = transactionTable.getTable();
            System.out.println("table=" + table.getName().orElse("unknown")
                    + " account=" + transactionTable.getAccountReference()
                    + " rows=" + table.getRows().size());
            table.getRows().forEach(row -> System.out.println("row=" + table.getColumns().stream()
                    .map(column -> column.getName().orElseThrow() + "="
                            + row.getCell(column.getName().orElseThrow())
                                    .map(cell -> cell.getRawText()).orElse(""))
                    .collect(java.util.stream.Collectors.joining(", "))));
        }
        System.out.println("issues=" + result.issues().size());
        for (Issue issue : result.issues()) {
            System.out.println("issue=" + issue.getCode()
                    + " severity=" + issue.getSeverity()
                    + " attributes=" + issue.getAttributes());
        }
    }
}
