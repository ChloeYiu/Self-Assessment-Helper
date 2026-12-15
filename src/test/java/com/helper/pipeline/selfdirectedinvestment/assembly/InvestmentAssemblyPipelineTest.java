package com.helper.pipeline.selfdirectedinvestment.assembly;

import static org.junit.Assert.assertEquals;

import com.helper.config.CurrencyCode;
import com.helper.config.TaxYear;
import com.helper.income.config.CapitalGainCalculationMethod;
import com.helper.income.config.DividendCalculationMethod;
import com.helper.income.config.SecurityConfig;
import com.helper.income.config.SecurityConfigEnums.CapitalGainCalculationMethodType;
import com.helper.income.config.SecurityConfigEnums.DividendCalculationMethodType;
import com.helper.income.config.SecurityConfigEnums.EriReportFormat;
import com.helper.income.config.SecurityConfigs;
import com.helper.income.implementation.Security;
import com.helper.income.implementation.Trade;
import com.helper.income.implementation.TradeType;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentPipelineInput;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentSourceType;
import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentSourceInput;
import com.helper.pipeline.selfdirectedinvestment.consolidation.SourceConsolidationResult;
import com.helper.pipeline.selfdirectedinvestment.consolidation.SourceConsolidator;
import com.helper.pipeline.selfdirectedinvestment.importer.Position;
import com.helper.pipeline.selfdirectedinvestment.importer.SelfDirectedInvestmentSourceResult;
import com.helper.pipeline.selfdirectedinvestment.importer.ibkr.IbkrSourceResult;
import com.helper.pipeline.selfdirectedinvestment.importer.ibkr.IbkrImportInput;
import com.helper.pipeline.selfdirectedinvestment.support.SecuritySupportResolver;
import com.helper.pipeline.source.SourceFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.Test;

public class InvestmentAssemblyPipelineTest {
    @Test
    public void assemble_consolidatesEveryImportedResultFromTheSelectedBrokerFlow() throws Exception {
        Security acwi = new Security("IE00B44Z5B48", "ACWI", "ACWI", CurrencyCode.USD);
        SelfDirectedInvestmentSourceResult firstResult = sourceResult(
                acwi, "BUY_1", "U123", new BigDecimal("4"));
        SelfDirectedInvestmentSourceResult secondResult = sourceResult(
                acwi, "BUY_2", "U456", new BigDecimal("6"));
        SourceFactory<SelfDirectedInvestmentSourceInput, SelfDirectedInvestmentSourceResult> factory =
                input -> () -> List.of(firstResult, secondResult);
        InvestmentAssemblyPipeline pipeline = new InvestmentAssemblyPipeline(
                new SecurityConfigs(List.of(config(acwi.getIdentifier()))),
                Set.of(DividendCalculationMethodType.NON_UK_ACCUMULATING_FUND),
                Map.of(SelfDirectedInvestmentSourceType.IBKR, factory),
                new SecuritySupportResolver(),
                new SourceConsolidator());
        SelfDirectedInvestmentPipelineInput input = new SelfDirectedInvestmentPipelineInput(
                List.of(),
                Map.of(
                        SelfDirectedInvestmentSourceType.IBKR,
                        new IbkrImportInput(null, LocalDate.of(2024, 10, 6), LocalDate.of(2026, 5, 5))));

        SourceConsolidationResult result = pipeline.assemble(TaxYear.of(2025), input);

        assertEquals(1, result.securities().size());
        assertEquals(List.of("BUY_1", "BUY_2"), result.securities().get(0)
                .trades().stream().map(Trade::getTradeId).toList());
        assertEquals(0, new BigDecimal("10").compareTo(
                result.securities().get(0).holdingSnapshot().getQuantity()));
    }

    private static SelfDirectedInvestmentSourceResult sourceResult(
            Security security,
            String tradeId,
            String accountId,
            BigDecimal quantity
    ) {
        LocalDate cutoffDate = LocalDate.of(2024, 10, 6);
        return new IbkrSourceResult(
                List.of(security),
                List.of(new Trade(
                        tradeId,
                        LocalDate.of(2025, 4, 7),
                        security,
                        TradeType.BUY,
                        BigDecimal.ONE,
                        new BigDecimal("10"),
                        BigDecimal.ZERO)),
                List.of(new Position(
                        "test", accountId, security.getIdentifier(), security.getTicker(), quantity, cutoffDate)),
                cutoffDate,
                LocalDate.of(2026, 5, 5),
                List.of());
    }

    private static SecurityConfig config(String isin) {
        return new SecurityConfig(
                isin,
                new DividendCalculationMethod(
                        DividendCalculationMethodType.NON_UK_ACCUMULATING_FUND,
                        EriReportFormat.SSGA_SPDR_UK_REPORTABLE_INCOME),
                new CapitalGainCalculationMethod(CapitalGainCalculationMethodType.STANDARD_SECURITY_POOLING));
    }
}
