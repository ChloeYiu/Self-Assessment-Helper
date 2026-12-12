# Design: provider source factories

## Context

See [proposal.md](proposal.md) for the motivation. `ManagedInvestmentPipeline` directly creates `JpmpiImporter`, while `ForeignSavingsPipeline` directly creates `CitiStatementMapper` and `CitiStatementImporter`. Both pipeline inputs are an untyped `List<Pdf>`, so neither can select a second provider without editing the pipeline itself.

`ManagedInvestmentSourceResult` and `ForeignSavingsSourceResult` already provide the two pipeline-specific contracts that result assemblers consume. The archived managed-investment design explicitly deferred grouping selected PDFs by provider. This change applies that decision before HSBC HK foreign savings is implemented.

## Goals / Non-Goals

**Goals:**

- Make managed investment and foreign savings select opaque source inputs by their own source identities.
- Let each pipeline own a reusable typed dispatcher for its registered source factories.
- Move provider-stage composition out of the pipeline: a provider source flow coordinates its provider, mapper, extractor where needed, and importer.
- Preserve each pipeline's existing shared source-result contract and one result-assembler join point.

**Non-Goals:**

- Refactor self-directed investment or generalise its broker-source assembly.
- Create a global registry that allows any provider to run in any tax domain.
- Build the CLI/UI prompts or change how paths and uploads become `Pdf` values.
- Add HSBC business logic; its later source flow will register through this structure.

## Inputs, outputs, side effects, and error behavior

| Item | Design |
| --- | --- |
| Inputs | `Map<ManagedInvestmentSource, ManagedInvestmentSourceInput>` or `Map<ForeignSavingsSource, ForeignSavingsSourceInput>`; the matching pipeline's typed source-factory dispatcher; existing run resources such as FX documents |
| Output | One provider-neutral source result per imported document, followed by the existing pipeline result |
| Side effects | Source-specific reads such as local document access or provider API retrieval. No source flow mutates an income aggregate or configuration registry. |
| Validation | A selected source key must be registered for that top-level pipeline. A source flow validates its own provider documents as it does today. |
| Errors | An unsupported selected source creates a recoverable pipeline issue and does not prevent other registered groups from importing. Existing unreadable-document and provider-format behavior remains local to the source flow. |

## Decisions

### D001 - Each pipeline owns its source identity

`ManagedInvestmentPipelineInput` will hold `Map<ManagedInvestmentSource, ManagedInvestmentSourceInput>`; `ForeignSavingsPipelineInput` will hold `Map<ForeignSavingsSource, ForeignSavingsSourceInput>`. Each source type belongs in its pipeline package and lists only sources that pipeline can import. Each source-input interface belongs to its pipeline package and hides provider input mechanics from the outer pipeline.

This replaces `DataSource` at this boundary. `DataSource` is a general ingestion-era enum and cannot say which sources are valid for a specific tax pipeline. Pipeline-owned source types make that ownership explicit: `ManagedInvestmentSource.JPMPI` and `ForeignSavingsSource.CITI` are the initial values, while `ForeignSavingsSource.HSBC_HK` is added when HSBC is onboarded. The older enum is left unchanged unless another active caller still needs it.

### D002 - Use a generic source-factory dispatcher owned by each top-level pipeline

`SourceFactoryDispatcher<S, I, R>` is a reusable generic component. It owns an immutable `Map<S, SourceFactory<I, R>>` and, for a selected pipeline-owned source `S` plus opaque pipeline-owned input `I`, creates that provider's typed source flow. `SourceFactory<I, R>` builds a `SourceFlow<R>`, while `SourceFlow<R>` exposes only `runImport()`.

`ManagedInvestmentPipeline` owns `SourceFactoryDispatcher<ManagedInvestmentSource, ManagedInvestmentSourceInput, ManagedInvestmentSourceResult>`. `ForeignSavingsPipeline` owns `SourceFactoryDispatcher<ForeignSavingsSource, ForeignSavingsSourceInput, ForeignSavingsSourceResult>`. The dispatcher is generic over source identity, opaque source input, and source-result contract, so it reuses provider selection without hiding that a managed result and a foreign-savings result mean different things.

The dispatcher returns an absent selection for an unknown source. It does not create an `Issue`, because it cannot know the domain-owned issue code or decide whether the caller can continue. The outer pipeline turns that absent selection into its own recoverable issue, continues its remaining selections, and then calls its result assembler.

A global source enum, `Map<Object, Object>`, or generic source-result hierarchy was rejected. A provider result has different meaning in each tax domain, and each assembler needs a concrete shared contract. Putting the dispatcher inside the top-level pipeline keeps registration close to the only pipeline that can use it.

### D003 - A provider source flow owns its internal stages

A provider source flow is the compositional boundary:

- JPMPI source flow owns `JpmpiPdfProvider`, `JpmpiMapper`, and `JpmpiImporter`.
- Citi source flow owns `CitiStatementMapper`, `CitiSavingsExtractor`, and `CitiStatementImporter` through their existing call sequence.
- A later HSBC source flow owns its own mapper, extractor, and importer.

The top-level pipeline only selects a flow, collects its shared source results, and invokes the existing result assembler. An importer does not wrap a mapper or extractor; the provider source flow owns all three as peer stages.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}} }%%
flowchart TD
    Input(["ForeignSavingsPipelineInput.java<br/>Map ForeignSavingsSource to source inputs"])
    Registration(["Map ForeignSavingsSource to SourceFactory<br/>application source registrations"])
    Result(["ForeignSavingsPipelineResult.java<br/>foreign-saving sources and issues"])

    subgraph Pipeline["ForeignSavingsPipeline.java<br/>selects sources and assembles one result"]
        direction TB
        Dispatcher["SourceFactoryDispatcher.java proposed<br/>selects a typed source flow"]
        CitiFlow["CitiForeignSavingsSource.java proposed<br/>runs the selected Citi source input"]
        CitiResult(["CitiForeignSavingsSourceResult.java<br/>Citi facts and issues"])
        FutureFlow["FutureForeignSavingsSource.java proposed<br/>runs its selected source input"]
        FutureResult(["FutureForeignSavingsSourceResult.java<br/>future facts and issues"])
        SourceResults(["List ForeignSavingsSourceResult<br/>provider-neutral source facts"])
        Assembler["ForeignSavingsResultAssembler.java<br/>builds one foreign-savings result"]

        Dispatcher --> CitiFlow --> CitiResult --> SourceResults --> Assembler
        Dispatcher --> FutureFlow --> FutureResult --> SourceResults
    end

    Input --> Dispatcher
    Registration --> Dispatcher
    Assembler --> Result

    classDef worker fill:#334155,stroke:#94a3b8,color:#ffffff
    classDef data fill:#475569,stroke:#cbd5e1,color:#ffffff
    class Dispatcher,Assembler,CitiFlow,FutureFlow worker
    class Input,Registration,CitiResult,FutureResult,SourceResults,Result data
    style Pipeline fill:#111827,stroke:#6b7280,color:#ffffff
```

The same dispatcher pattern applies to managed investment. Its source flow is shorter because a JPMPI tax pack already contains provider-reported filing totals, so it needs no transaction extractor.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}} }%%
flowchart TD
    Input(["ManagedInvestmentPipelineInput.java<br/>Map ManagedInvestmentSource to source inputs"])
    Registration(["Map ManagedInvestmentSource to SourceFactory<br/>application source registrations"])
    Result(["ManagedInvestmentPipelineResult.java<br/>reported amounts and issues"])

    subgraph Pipeline["ManagedInvestmentPipeline.java<br/>selects sources and assembles one result"]
        direction TB
        Dispatcher["SourceFactoryDispatcher.java proposed<br/>selects a typed source flow"]
        JpmpiFlow["JpmpiManagedInvestmentSource.java proposed<br/>runs the selected JPMPI source input"]
        JpmpiResult(["JpmpiSourceResult.java proposed<br/>JPMPI reported amounts and issues"])
        FutureFlow["FutureManagedInvestmentSource.java proposed<br/>runs its selected source input"]
        FutureResult(["FutureManagedInvestmentSourceResult.java<br/>future amounts and issues"])
        SourceResults(["List ManagedInvestmentSourceResult<br/>provider-neutral reported facts"])
        Assembler["ManagedInvestmentResultAssembler.java<br/>builds one managed-investment result"]

        Dispatcher --> JpmpiFlow --> JpmpiResult --> SourceResults --> Assembler
        Dispatcher --> FutureFlow --> FutureResult --> SourceResults
    end

    Input --> Dispatcher
    Registration --> Dispatcher
    Assembler --> Result

    classDef worker fill:#334155,stroke:#94a3b8,color:#ffffff
    classDef data fill:#475569,stroke:#cbd5e1,color:#ffffff
    class Dispatcher,Assembler,JpmpiFlow,FutureFlow worker
    class Input,Registration,JpmpiResult,FutureResult,SourceResults,Result data
    style Pipeline fill:#111827,stroke:#6b7280,color:#ffffff
```

### D004 - The application keeps default source registrations, while caller input only chooses among them

The application composition path supplies the currently supported source-factory maps: JPMPI for managed investment and Citi for foreign savings. Each pipeline constructs and owns its typed dispatcher from that map, so a caller can construct a narrower or broader pipeline composition later. A calculation input selects source identities plus opaque pipeline-owned inputs; it does not construct stages or supply importer classes.

This is separate from `TaxCalculator`'s existing map of top-level `TaxPipelineType` factories. The calculator continues to choose a top-level domain. Once a domain is selected, its factory builds that domain with the appropriate source registrations.

### D005 - Unsupported groups are reviewable, not fatal

If the pipeline's dispatcher has no factory for a selected pipeline-owned source, the pipeline produces a domain-owned recoverable issue and continues with other groups. This protects a completed calculation when one optional provider is unavailable, while making it impossible to silently ignore supplied documents.

An exception for the whole calculation was rejected because independent provider groups can produce useful valid tax facts. A result with no registered groups still returns a result plus issues; existing assembler behavior decides whether a zero-source result is otherwise valid.

### D006 - Defer self-directed investment until its source boundary is designed

Self-directed investment cannot use the managed/savings pattern directly. An IBKR import returns raw securities, trades, positions, coverage, and issues. Before dividend or capital-gain preparation, those raw facts must pass through security support resolution and cross-source `SourceConsolidator` logic. A broker factory will eventually create a raw `SourceImportResult`; the self-directed assembly pipeline, not a broker factory, must own support resolution and consolidation across all selected brokers.

Keeping its current single-IBKR path avoids hiding this cross-source responsibility inside a generic factory prematurely.

## Risks / Trade-offs

- [A source is accidentally registered in an unsuitable domain] → pipeline-owned source types prevent an unrelated source from appearing in that pipeline's input type.
- [Provider documents are put under the wrong key] → source selection is explicit; the selected flow validates document format and returns its existing provider issues.
- [A later provider uses an API or another input form] → the source-input interface keeps that input inside the pipeline boundary; only that provider factory and source flow need to understand it.
- [Self-directed investment seems inconsistent] → document its special consolidation boundary now and defer code until multiple brokers are actually onboarded.

## Migration Plan

1. Add the source-factory contracts and provider-keyed input representation without changing source-result or result-assembler contracts.
2. Rename `JpmpiImportResult` to `JpmpiSourceResult`, introduce the JPMPI provider source flow, register it in `ManagedInvestmentPipeline`, and preserve the existing manual tax-calculator flow.
3. Introduce the Citi provider source flow, register it in `ForeignSavingsPipeline`, and preserve the existing Citi calculation flow.
4. Record supported-source registration in the relevant flows. Do not migrate self-directed investment in this change.

Rollback is local: restore the current single-provider pipeline construction and input representation. Provider importers and result assemblers remain unchanged.
