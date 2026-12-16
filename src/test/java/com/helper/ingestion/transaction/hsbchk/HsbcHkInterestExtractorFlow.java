package com.helper.ingestion.transaction.hsbchk;

import com.helper.issue.Issue;
import com.helper.pipeline.foreignbank.hsbchk.HsbcHkSourceResult;
import com.helper.pipeline.foreignbank.hsbchk.HsbcHkStatementImporter;
import com.helper.util.pdf.Pdf;
import com.helper.util.table.TabularTable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/** Manual local flow for inspecting HSBC interest extraction from statement PDFs. */
public final class HsbcHkInterestExtractorFlow {
    private static final Path DEFAULT_STATEMENT_DIRECTORY = Path.of("files/hsbchk");

    private HsbcHkInterestExtractorFlow() {
    }

    public static void main(String[] args) throws Exception {
        HsbcHkStatementMapper mapper = new HsbcHkStatementMapper();
        HsbcHkStatementImporter importer = new HsbcHkStatementImporter();
        for (Path statementPath : statementPaths(args)) {
            HsbcHkSourceResult result = importer.importSource(
                    mapper.mapPdf(new Pdf(statementPath)));
            printResult(statementPath, result);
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

    private static void printResult(Path statementPath, HsbcHkSourceResult result) {
        System.out.println("file=" + statementPath.getFileName());
        TabularTable table = result.interestTable().getTable();
        System.out.println("interestRows=" + table.getRows().size());
        table.getRows().forEach(row -> System.out.println("row=" + row.getCells().stream()
                .map(cell -> cell.getRawText()).collect(Collectors.joining(", "))));
        System.out.println("timeDepositRows=" + result.timeDepositRows().size());
        System.out.println("issues=" + result.issues().size());
        for (Issue issue : result.issues()) {
            System.out.println("issue=" + issue.getCode()
                    + " severity=" + issue.getSeverity());
        }
    }
}
