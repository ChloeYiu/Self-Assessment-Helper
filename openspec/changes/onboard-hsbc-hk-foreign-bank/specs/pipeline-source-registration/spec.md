# Spec Delta

## MODIFIED Requirements

### Requirement: R2 Pipeline-owned provider registration
The system SHALL let each top-level document pipeline own a typed source-factory dispatcher containing the provider source flows it supports. The foreign-bank pipeline SHALL register Citi and HSBC Hong Kong as independently selectable sources.

#### Scenario: Registered provider is not selected
- **WHEN** a provider source flow is registered but its document group is absent from a calculation input
- **THEN** the pipeline does not invoke that source flow

#### Scenario: Citi and HSBC Hong Kong are selected
- **WHEN** a foreign-bank input contains document groups for both Citi and HSBC Hong Kong
- **THEN** the pipeline runs both provider source flows and assembles their returned interest facts into one foreign-bank result

### Requirement: R7 Tax calculation request owns selected pipeline inputs
The system SHALL accept one immutable pipeline-input map on `TaxCalculationRequest`, keyed by `TaxPipelineType`. The map keys SHALL determine the selected top-level pipelines. `TaxCalculator` SHALL validate each input type, create the matching pipeline directly from that input and shared run resources, and reject a mismatched pipeline type and input before starting a provider import.

#### Scenario: User supplies Citi statements
- **WHEN** a caller creates a request containing `FOREIGN_BANK` mapped to a `ForeignBankPipelineInput` with Citi PDFs
- **THEN** the calculator creates the foreign-bank pipeline from that input and runs the selected Citi source

#### Scenario: User supplies HSBC Hong Kong statements
- **WHEN** a caller creates a request containing `FOREIGN_BANK` mapped to a `ForeignBankPipelineInput` with HSBC Hong Kong PDFs
- **THEN** the calculator creates the foreign-bank pipeline from that input and runs the selected HSBC Hong Kong source

#### Scenario: Local default run
- **WHEN** a caller creates `TaxCalculationRequest.defaultFor(taxYear)`
- **THEN** the request selects every currently registered pipeline, using the default IBKR input, the JPMPI tax pack in `files/jpmci`, Citi statement PDFs in `files/citi`, and HSBC Hong Kong statement PDFs in `files/hsbchk`
