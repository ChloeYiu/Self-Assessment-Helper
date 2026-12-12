package com.helper.pipeline.foreignsavings;

import com.helper.calculations.TaxCalculationRequest;
import com.helper.ingestion.transaction.citi.CitiStatementMapper;
import com.helper.pipeline.TaxPipeline;
import com.helper.support.registry.Registry;
import com.helper.support.registry.RegistryKeys;
import java.io.IOException;
import com.helper.pipeline.foreignsavings.citi.CitiStatementImporter;
import com.helper.util.pdf.Pdf;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Coordinates selected foreign-savings source importers and the result assembler. */
public final class ForeignSavingsPipeline implements TaxPipeline {
    private final Registry registry;
    private final ForeignSavingsPipelineInput input;
    private final CitiStatementMapper citiStatementMapper;
    private final CitiStatementImporter citiStatementImporter;
    private final ForeignSavingsResultAssembler resultAssembler;

    /** Creates the registry-bound foreign-savings pipeline. */
    public ForeignSavingsPipeline(Registry registry) {
        this(
                registry,
                Objects.requireNonNull(registry, "registry")
                        .require(RegistryKeys.FOREIGN_SAVINGS_PIPELINE_INPUT),
                new CitiStatementMapper(),
                new CitiStatementImporter(),
                new ForeignSavingsResultAssembler());
    }

    ForeignSavingsPipeline(
            Registry registry,
            ForeignSavingsPipelineInput input,
            CitiStatementMapper citiStatementMapper,
            CitiStatementImporter citiStatementImporter,
            ForeignSavingsResultAssembler resultAssembler
    ) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.input = Objects.requireNonNull(input, "input");
        this.citiStatementMapper = Objects.requireNonNull(citiStatementMapper, "citiStatementMapper");
        this.citiStatementImporter = Objects.requireNonNull(citiStatementImporter, "citiStatementImporter");
        this.resultAssembler = Objects.requireNonNull(resultAssembler, "resultAssembler");
    }

    /** Runs the configured Citi import and foreign-savings result-assembly steps. */
    @Override
    public ForeignSavingsPipelineResult run(TaxCalculationRequest request)
            throws IOException, InterruptedException {
        Objects.requireNonNull(request, "request");
        List<ForeignSavingsSourceResult> sourceResults = new ArrayList<>();
        for (Pdf pdf : input.getPdfs()) {
            sourceResults.add(citiStatementImporter.importSource(citiStatementMapper.mapPdf(pdf)));
        }
        return resultAssembler.assemble(request.taxYear(), sourceResults, registry);
    }
}
