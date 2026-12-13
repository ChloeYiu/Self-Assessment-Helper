package com.helper.pipeline.selfdirectedinvestment.importer.ibkr;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.helper.pipeline.selfdirectedinvestment.SelfDirectedInvestmentSourceInput;
import com.helper.pipeline.selfdirectedinvestment.importer.SelfDirectedInvestmentSourceResult;
import com.helper.pipeline.source.SourceFlow;
import java.time.LocalDate;
import java.util.List;
import org.junit.Test;

public class IbkrSelfDirectedInvestmentSourceFactoryTest {
    @Test
    public void create_buildsFlowThatImportsTheSuppliedIbkrRequest() throws Exception {
        IbkrImportInput input = new IbkrImportInput(
                null, LocalDate.of(2025, 4, 6), LocalDate.of(2026, 4, 5));
        IbkrImporter importer = mock(IbkrImporter.class);
        SelfDirectedInvestmentSourceResult expectedResult = new SelfDirectedInvestmentSourceResult(
                List.of(), List.of(), List.of(), input.getRequestedStartDate(), input.getRequestedEndDate(), List.of());
        when(importer.importSource(input)).thenReturn(expectedResult);

        SourceFlow<SelfDirectedInvestmentSourceResult> flow =
                new IbkrSelfDirectedInvestmentSourceFactory(importer).create(input);

        assertEquals(List.of(expectedResult), flow.runImport());
        verify(importer).importSource(input);
    }

    @Test(expected = IllegalArgumentException.class)
    public void create_rejectsAnotherBrokerInputType() {
        new IbkrSelfDirectedInvestmentSourceFactory(mock(IbkrImporter.class)).create(
                new SelfDirectedInvestmentSourceInput() {
                });
    }
}
