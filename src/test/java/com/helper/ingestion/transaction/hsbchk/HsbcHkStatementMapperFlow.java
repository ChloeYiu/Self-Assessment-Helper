package com.helper.ingestion.transaction.hsbchk;

import com.helper.issue.Issue;
import com.helper.util.pdf.Pdf;
import com.helper.util.table.TabularTable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/** Manual local flow for inspecting mapped HSBC statement tables. */
public final class HsbcHkStatementMapperFlow {
    private static final Path DEFAULT_STATEMENT_DIRECTORY = Path.of("files/hsbchk");

    private HsbcHkStatementMapperFlow() {
    }

    public static void main(String[] args) throws Exception {
        HsbcHkStatementMapper mapper = new HsbcHkStatementMapper();
        for (Path statementPath : statementPaths(args)) {
            printResult(statementPath, mapper.mapPdf(new Pdf(statementPath)));
        }
    }

    private static List<Path> statementPaths(String[] args) throws Exception {
        if (args.length > 0) {
            return java.util.Arrays.stream(args).map(Path::of).toList();
        }
        try (var paths = Files.list(DEFAULT_STATEMENT_DIRECTORY)) {
            return paths.filter(path -> path.getFileName().toString().endsWith(".pdf"))
                    .sorted().toList();
        }
    }

    private static void printResult(Path statementPath, HsbcHkStatementMappingResult result) {
        System.out.println("file=" + statementPath.getFileName());
        System.out.println("tables=" + result.transactionTables().size());
        for (HsbcHkTransactionTable transactionTable : result.transactionTables()) {
            TabularTable table = transactionTable.table();
            System.out.println("table=" + table.getName().orElse("unknown")
                    + " type=" + transactionTable.type()
                    + " statementDate=" + transactionTable.statementDate()
                    + " rows=" + table.getRows().size());
            table.getRows().forEach(row -> System.out.println("row=" + table.getColumns().stream()
                    .map(column -> column.getName().orElseThrow() + "="
                            + row.getCell(column.getName().orElseThrow())
                                    .map(cell -> cell.getRawText()).orElse(""))
                    .collect(Collectors.joining(", "))));
        }
        System.out.println("issues=" + result.issues().size());
        for (Issue issue : result.issues()) {
            System.out.println("issue=" + issue.getCode()
                    + " severity=" + issue.getSeverity()
                    + " attributes=" + issue.getAttributes());
        }
    }
}
