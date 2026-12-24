# Design: provider source factories

## Context

See [proposal.md](proposal.md) for the motivation. `ManagedInvestmentPipeline` directly creates `JpmpiImporter`, while `ForeignBankPipeline` directly creates `CitiStatementMapper` and `CitiStatementImporter`. Both pipeline inputs are an untyped `List<Pdf>`, so neither can select a second provider without editing the pipeline itself.

`ManagedInvestmentSourceResult` and `ForeignBankSourceResult` already provide the two pipeline-specific contracts that result assemblers consume. The archived managed-investment design explicitly deferred grouping selected PDFs by provider. This change applies that decision before HSBC HK foreign-bank ingestion is implemented.

## Goals / Non-Goals

**Goals:**

- Make managed investment and foreign-bank pipelines select opaque source inputs by their own source identities.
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
| Inputs | `Map<ManagedInvestmentSourceType, ManagedInvestmentSourceInput>` or `Map<ForeignBankSourceType, ForeignBankSourceInput>`; the matching pipeline's typed source-factory dispatcher; existing run resources such as FX documents |
| Output | One provider-neutral source result per imported document, followed by the existing pipeline result |
| Side effects | Source-specific reads such as local document access or provider API retrieval. No source flow mutates an income aggregate or configuration registry. |
| Validation | A selected source key must be registered for that top-level pipeline. A source flow validates its own provider documents as it does today. |
| Errors | An unsupported selected source creates a recoverable pipeline issue and does not prevent other registered groups from importing. Existing unreadable-document and provider-format behavior remains local to the source flow. |

## Decisions

### D001 - Each pipeline owns its source identity

`ManagedInvestmentPipelineInput` will hold `Map<ManagedInvestmentSourceType, ManagedInvestmentSourceInput>`; `ForeignBankPipelineInput` will hold `Map<ForeignBankSourceType, ForeignBankSourceInput>`. Each source type belongs in its pipeline package and lists only sources that pipeline can import. Each source-input interface belongs to its pipeline package and hides provider input mechanics from the outer pipeline.

This replaces `DataSource` at this boundary. `DataSource` is a general ingestion-era enum and cannot say which sources are valid for a specific tax pipeline. Pipeline-owned source types make that ownership explicit: `ManagedInvestmentSourceType.JPMPI` and `ForeignBankSourceType.CITI` are the initial values, while `ForeignBankSourceType.HSBC_HK` is added when HSBC is onboarded. The older enum is left unchanged unless another active caller still needs it.

### D002 - Use a generic source-factory dispatcher owned by each top-level pipeline

`SourceFactoryDispatcher<S, I, R>` is a reusable generic component. It owns an immutable `Map<S, SourceFactory<I, R>>` and, for a selected pipeline-owned source `S` plus opaque pipeline-owned input `I`, creates that provider's typed source flow. `SourceFactory<I, R>` builds a `Source<R>`, while `Source<R>` exposes only `runImport()`.

`ManagedInvestmentPipeline` owns `SourceFactoryDispatcher<ManagedInvestmentSourceType, ManagedInvestmentSourceInput, ManagedInvestmentSourceResult>`. `ForeignBankPipeline` owns `SourceFactoryDispatcher<ForeignBankSourceType, ForeignBankSourceInput, ForeignBankSourceResult>`. The dispatcher is generic over source identity, opaque source input, and source-result contract, so it reuses provider selection without hiding that a managed result and a foreign-bank result mean different things.

The dispatcher returns an absent selection for an unknown source. It does not create an `Issue`, because it cannot know the domain-owned issue code or decide whether the caller can continue. The outer pipeline turns that absent selection into its own recoverable issue, continues its remaining selections, and then calls its result assembler.

A global source enum, `Map<Object, Object>`, or generic source-result hierarchy was rejected. A provider result has different meaning in each tax domain, and each assembler needs a concrete shared contract. Putting the dispatcher inside the top-level pipeline keeps registration close to the only pipeline that can use it.

### D003 - A provider source flow owns its internal stages

A provider source flow is the compositional boundary. Its source input, importer, and source result live beside its `Source` and `SourceFactory` in the owning pipeline's provider package. Those types express the tax-domain handoff: `IbkrSourceResult` implements `SelfDirectedInvestmentSourceResult`, `JpmpiSourceResult` implements `ManagedInvestmentSourceResult`, and `CitiSourceResult` implements `ForeignBankSourceResult`.

Ingestion keeps source-material mechanics only: the IBKR Flex API, XML mapper, and table extractors remain under `ingestion/trade/ibkr`; the JPMPI PDF provider and statement mapper remain under `ingestion/taxstatement/jpmpi`; and the Citi statement mapper and table extractor remain under `ingestion/transaction/citi`. `SelfDirectedInvestmentSourceResult` remains in the shared self-directed pipeline package as the provider-neutral interface; `IbkrSourceResult` is its provider-specific record implementation. Immutable source inputs are records. `JpmpiSourceResult` remains a class because the mapper incrementally adds its reported amounts.

A provider source flow is the compositional boundary:

- JPMPI source flow owns `JpmpiImporter` and `JpmpiMapper`; the importer calls the shared `PdfTextExtractor`.
- Citi source flow owns `CitiStatementMapper`, `CitiInterestExtractor`, and `CitiStatementImporter` through their existing call sequence.
- A later HSBC source flow owns its own mapper, extractor, and importer.

The top-level pipeline only selects a flow, collects its shared source results, and invokes the existing result assembler. An importer does not wrap a mapper or extractor; the provider source flow owns all three as peer stages.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}} }%%
flowchart TD
    Input(["ForeignBankPipelineInput.java<br/>Map ForeignBankSourceType to source inputs"])
    Registration(["Map ForeignBankSourceType to SourceFactory<br/>application source registrations"])
    Result(["ForeignBankPipelineResult.java<br/>foreign-saving sources and issues"])

    subgraph Pipeline["ForeignBankPipeline.java<br/>selects sources and assembles one result"]
        direction TB
        Dispatcher["SourceFactoryDispatcher.java proposed<br/>selects a typed source flow"]
        CitiFlow["CitiForeignBankSource.java proposed<br/>runs the selected Citi source input"]
        CitiResult(["CitiSourceResult.java<br/>Citi facts and issues"])
        FutureFlow["FutureForeignBankSource.java proposed<br/>runs its selected source input"]
        FutureResult(["FutureForeignBankSourceResult.java<br/>future facts and issues"])
        SourceResults(["List ForeignBankSourceResult<br/>provider-neutral source facts"])
        Assembler["ForeignBankResultAssembler.java<br/>builds one foreign-bank result"]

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
    Input(["ManagedInvestmentPipelineInput.java<br/>Map ManagedInvestmentSourceType to source inputs"])
    Registration(["Map ManagedInvestmentSourceType to SourceFactory<br/>application source registrations"])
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

The application composition path supplies the currently supported source-factory maps: JPMPI for managed investment and Citi for foreign bank. Each pipeline constructs and owns its typed dispatcher from that map, so a caller can construct a narrower or broader pipeline composition later. A calculation input selects source identities plus opaque pipeline-owned inputs; it does not construct stages or supply importer classes.

Each calculation owns its `TaxPipelineCatalog` and working `Registry`. A `TaxPipelineDefinition` binds one pipeline type to its expected input class and pipeline factory. `TaxPipelineCatalog` contains the definitions available for that calculation; `TaxCalculator` knows only generic pipeline contracts. `TaxCalculationRequest` holds an immutable `Map<TaxPipelineType, TaxPipelineInput>`: its keys choose the top-level domains and its values contain the completed source inputs. A calculator instance receives its request and pipeline catalog at construction, creates its internal working registry, then `run()` validates every request input before creating each matching pipeline directly from its typed input and the shared working resources. The request owns the one tax year for the calculation; individual pipeline inputs do not duplicate it. The CLI or UI supplies PDFs, broker settings, and source choices before it creates the request; it never writes to the internal working registry.

`TaxCalculationRequest.defaultFor(taxYear)` is the local starter request. It selects every currently registered pipeline: it constructs the default IBKR Flex import, reads `files/jpmci/tax-pack.pdf` for managed investment, and reads the sorted Citi PDFs in `files/citi` for foreign bank. A CLI or UI instead creates an explicit request with user-supplied documents.

### D005 - Unsupported groups are reviewable, not fatal

If the pipeline's dispatcher has no factory for a selected pipeline-owned source, the pipeline produces a domain-owned recoverable issue and continues with other groups. This protects a completed calculation when one optional provider is unavailable, while making it impossible to silently ignore supplied documents.

An exception for the whole calculation was rejected because independent provider groups can produce useful valid tax facts. A result with no registered groups still returns a result plus issues; existing assembler behavior decides whether a zero-source result is otherwise valid.

### D006 - Define the self-directed source boundary and register a complete pipeline input

Self-directed investment cannot use the managed/savings pattern directly. A broker import returns raw securities, trades, positions, coverage, and issues. `InvestmentAssemblyPipeline` is the shared assembly wrapper: it selects broker flows, resolves security support for every raw broker import, and passes the complete `List<PreparedSource>` to `SourceConsolidator`. `SelfDirectedInvestmentPipeline` owns that assembly wrapper, then uses its one `SourceConsolidationResult` for dividend and future capital-gain preparation.

The implemented initial source-factory shape is below. IBKR is the only registered broker today; another broker remains a proposed addition.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}} }%%
flowchart TD
    Input(["SelfDirectedInvestmentPipelineInput.java<br/>tax year, opening CG state, broker source inputs"])
    Registration(["Map SelfDirectedInvestmentSourceType to SourceFactory<br/>broker source registrations"])
    Result(["SelfDirectedInvestmentPipelineResult.java<br/>dividend sources, future CG sources, issues"])

    subgraph Pipeline["SelfDirectedInvestmentPipeline.java<br/>prepares investment income from one shared assembly"]
        direction TB
        subgraph Assembly["InvestmentAssemblyPipeline.java<br/>selects, resolves, and consolidates all broker imports"]
            direction TB
            Dispatcher["SourceFactoryDispatcher.java<br/>selects one broker source flow per input"]
            IbkrFlow["IbkrSelfDirectedInvestmentSource.java<br/>imports IBKR raw facts"]
            OtherBrokerFlow["OtherBrokerSelfDirectedInvestmentSource.java proposed<br/>imports another broker's raw facts"]
            ImportResults(["List SelfDirectedInvestmentSourceResult<br/>securities, trades, positions, issues"])
            Resolver["SecuritySupportResolver.java<br/>resolves support for every raw import"]
            PreparedSources(["List PreparedSource<br/>one raw import paired with one support result"])
            Consolidator["SourceConsolidator.java<br/>combines supported facts across prepared sources by ISIN"]
            ConsolidationResult(["SourceConsolidationResult.java<br/>consolidated securities and issues"])

            Dispatcher --> IbkrFlow --> ImportResults
            Dispatcher --> OtherBrokerFlow --> ImportResults
            ImportResults --> Resolver --> PreparedSources --> Consolidator --> ConsolidationResult
        end

        Dividend["InvestmentDividendPipeline.java<br/>prepares dividend sources"]
        CapitalGain["InvestmentCapitalGainPipeline.java future<br/>prepares capital-gain sources"]
        PipelineResult(["SelfDirectedInvestmentPipelineResult.java<br/>combined investment sources and issues"])

        ConsolidationResult --> Dividend --> PipelineResult
        ConsolidationResult --> CapitalGain --> PipelineResult
    end

    Input --> Dispatcher
    Registration --> Dispatcher
    PipelineResult --> Result

    classDef worker fill:#334155,stroke:#94a3b8,color:#ffffff
    classDef data fill:#475569,stroke:#cbd5e1,color:#ffffff
    class Dispatcher,IbkrFlow,OtherBrokerFlow,Resolver,Consolidator,Dividend,CapitalGain worker
    class Input,Registration,ImportResults,PreparedSources,ConsolidationResult,PipelineResult,Result data
    style Pipeline fill:#111827,stroke:#6b7280,color:#ffffff
    style Assembly fill:#1f2937,stroke:#94a3b8,color:#ffffff
```

`TaxCalculator` creates this top-level pipeline directly from a complete `SelfDirectedInvestmentPipelineInput`. The calculation request supplies the tax year; the input selects IBKR with the local Flex configuration and contains opening capital-gain state. A CLI or UI can supply different broker inputs without changing the pipeline.

`SecuritySupportResolver` runs once for each `SelfDirectedInvestmentSourceResult`, so every support decision remains paired with the import that supplied the security, trades, positions, and provider issues. `InvestmentAssemblyPipeline` creates a complete `List<PreparedSource>` before calling `SourceConsolidator` once.

`SourceConsolidator` already accepts `List<PreparedSource>`, but the current assembly path gives it a singleton list. The runtime refactor makes that list real: each broker account may contribute one position at the shared cutoff, and trades and positions from every prepared source accumulate into the same `ConsolidatedSecurityFacts` for an ISIN. Tax treatment remains ISIN-keyed in the shared security configuration. If a later source supplies a different ticker, name, or currency, the consolidator keeps the first source's display metadata and emits one `INFO` issue; the difference does not split or block the merged security.

IBKR remains the only registered broker initially. The new boundary makes another broker an additive source flow instead of another assembly pipeline.

## Risks / Trade-offs

- [A source is accidentally registered in an unsuitable domain] → pipeline-owned source types prevent an unrelated source from appearing in that pipeline's input type.
- [Provider documents are put under the wrong key] → source selection is explicit; the selected flow validates document format and returns its existing provider issues.
- [A later provider uses an API or another input form] → the source-input interface keeps that input inside the pipeline boundary; only that provider factory and source flow need to understand it.
- [Self-directed investment seems inconsistent] → document its special consolidation boundary now and defer code until multiple brokers are actually onboarded.

## Migration Plan

1. Add the source-factory contracts and provider-keyed input representation without changing source-result or result-assembler contracts.
2. Rename `JpmpiImportResult` to `JpmpiSourceResult`, introduce the JPMPI provider source flow, register it in `ManagedInvestmentPipeline`, and preserve the existing manual tax-calculator flow.
3. Introduce the Citi provider source flow, register it in `ForeignBankPipeline`, and preserve the existing Citi calculation flow.
4. Register self-directed broker sources through the shared assembly path, with IBKR as the default input supplied by `TaxCalculator`.

Rollback is local: restore the current single-provider pipeline construction and input representation. Provider importers and result assemblers remain unchanged.
