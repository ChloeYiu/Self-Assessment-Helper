## MODIFIED Requirements

### Requirement: R7 Tax calculation request owns selected pipeline inputs
The system SHALL accept one immutable pipeline-input map on `TaxCalculationRequest`, keyed by `TaxPipelineType`. The map keys SHALL determine the selected top-level pipelines. `TaxCalculator` SHALL validate each input type, create the matching pipeline directly from that input and shared run resources, and reject a mismatched pipeline type and input before starting a provider import. A local manual flow MAY construct a request from sample source files; those file paths SHALL be owned by the flow rather than `TaxCalculationRequest`.

#### Scenario: User supplies Citi statements
- **WHEN** a caller creates a request containing `FOREIGN_BANK` mapped to a `ForeignBankPipelineInput` with Citi PDFs
- **THEN** the calculator creates the foreign-bank pipeline from that input and runs the selected Citi source

#### Scenario: Local default run
- **WHEN** `TaxCalculatorFlow` is run for 2025/26
- **THEN** the flow constructs a request with the local IBKR, JPMPI, Citi, HSBC HK, and Cahoot inputs before running the calculator
