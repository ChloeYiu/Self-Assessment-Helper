# pipeline-source-registration Specification

## Purpose

Allow each selected tax pipeline to import document groups through registered provider-specific source flows without changing that pipeline for every new provider.

## Requirements

### Requirement: R1 Pipeline-owned source selection
The system SHALL accept selected opaque source inputs keyed by a source identity owned by the managed-investment or foreign-bank pipeline.

#### Scenario: Multiple selected sources
- **WHEN** a calculation input contains source inputs for two registered sources in the same top-level pipeline
- **THEN** the pipeline creates and runs each matching provider source flow and assembles one pipeline result

### Requirement: R2 Pipeline-owned provider registration
The system SHALL let each top-level document pipeline own a typed source-factory dispatcher containing the provider source flows it supports.

#### Scenario: Registered provider is not selected
- **WHEN** a provider source flow is registered but its document group is absent from a calculation input
- **THEN** the pipeline does not invoke that source flow

### Requirement: R7 Tax calculation request owns selected pipeline inputs
The system SHALL accept one immutable pipeline-input map on `TaxCalculationRequest`, keyed by `TaxPipelineType`. The map keys SHALL determine the selected top-level pipelines. `TaxCalculator` SHALL validate each input type, create the matching pipeline directly from that input and shared run resources, and reject a mismatched pipeline type and input before starting a provider import.

#### Scenario: User supplies Citi statements
- **WHEN** a caller creates a request containing `FOREIGN_BANK` mapped to a `ForeignBankPipelineInput` with Citi PDFs
- **THEN** the calculator creates the foreign-bank pipeline from that input and runs the selected Citi source

#### Scenario: Local default run
- **WHEN** a caller creates `TaxCalculationRequest.defaultFor(taxYear)`
- **THEN** the request selects every currently registered pipeline, using the default IBKR input, the JPMPI tax pack in `files/jpmci`, and Citi statement PDFs in `files/citi`

### Requirement: R3 Provider-specific source isolation
The system SHALL keep source acquisition, mapping, extraction where needed, and importing inside the selected provider source flow before it returns that pipeline's shared source-result contract.

#### Scenario: Citi foreign-bank document
- **WHEN** a caller selects a Citi document group for foreign bank
- **THEN** the Citi source flow creates Citi facts and recoverable issues before the foreign-bank assembler receives its provider-neutral source result

### Requirement: R4 Unsupported selected provider
The system SHALL make an unregistered provider selected for a pipeline visible as a recoverable calculation issue and SHALL continue processing other selected registered providers.

#### Scenario: One unsupported and one supported source
- **WHEN** a foreign-bank input selects Citi and an unregistered source
- **THEN** the system imports Citi and returns an issue identifying the unregistered source

### Requirement: R5 Self-directed broker source selection
The system SHALL let `InvestmentAssemblyPipeline` select registered broker source flows from opaque self-directed source inputs, import raw broker facts, and resolve security support once per imported source.

#### Scenario: Selected IBKR broker source
- **WHEN** a calculation selects self-directed investment with the registered IBKR source input
- **THEN** the assembly pipeline imports IBKR facts, pairs them with one security-support result, and prepares one `PreparedSource`

### Requirement: R6 Cross-broker source consolidation
The system SHALL pass all prepared broker sources to `SourceConsolidator` in one call and merge supported trades and positions for the same ISIN into one consolidated security fact.

#### Scenario: Same ISIN from two broker sources
- **WHEN** two prepared broker sources contain supported facts for the same ISIN
- **THEN** the consolidator creates one consolidated security fact containing the trades and cutoff positions from both sources

#### Scenario: Same ISIN with different broker display metadata
- **WHEN** a later broker source reports a different ticker, name, or currency for an already consolidated ISIN
- **THEN** the consolidator retains the first source's display metadata, merges the facts, and returns an `INFO` issue describing the difference
