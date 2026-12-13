package com.helper.pipeline.selfdirectedinvestment;

import com.helper.income.implementation.capitalgain.model.CarryForwardSnapshot;
import com.helper.pipeline.TaxPipelineInput;
import com.helper.util.ListUtils;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Shared opening state and selected broker inputs for self-directed investment. */
public class SelfDirectedInvestmentPipelineInput implements TaxPipelineInput {
    private final List<CarryForwardSnapshot> openingCapitalGainSnapshots;
    private final Map<SelfDirectedInvestmentSource, SelfDirectedInvestmentSourceInput> sourceInputs;

    /** Creates shared state with no selected broker source; used for direct consolidation only. */
    public SelfDirectedInvestmentPipelineInput(List<CarryForwardSnapshot> openingCapitalGainSnapshots) {
        this(openingCapitalGainSnapshots, Map.of());
    }

    /** Creates shared tax-run state and the selected broker-specific import inputs. */
    public SelfDirectedInvestmentPipelineInput(
            List<CarryForwardSnapshot> openingCapitalGainSnapshots,
            Map<SelfDirectedInvestmentSource, SelfDirectedInvestmentSourceInput> sourceInputs
    ) {
        this.openingCapitalGainSnapshots = ListUtils.copyOrEmpty(openingCapitalGainSnapshots);
        this.sourceInputs = Map.copyOf(Objects.requireNonNull(sourceInputs, "sourceInputs"));
    }

    /** Returns supplied opening capital-gain carry-forward snapshots. */
    public List<CarryForwardSnapshot> getOpeningCapitalGainSnapshots() {
        return List.copyOf(openingCapitalGainSnapshots);
    }

    /** Returns the selected broker source inputs for this calculation run. */
    public Map<SelfDirectedInvestmentSource, SelfDirectedInvestmentSourceInput> getSourceInputs() {
        return sourceInputs;
    }

}
