## Purpose

Import annual UK bank interest summaries into the UK savings category while preserving their tax-year and account-level evidence.

## ADDED Requirements

### Requirement: R1 Annual summary import
The system SHALL read gross interest for each account in a selected Cahoot annual account summary and include the sum in UK savings income for that summary's tax year.

#### Scenario: Positive interest on two accounts
- **WHEN** a valid Cahoot summary reports positive gross interest for two accounts
- **THEN** the UK savings result includes both account amounts and their sum

#### Scenario: Zero interest
- **WHEN** a valid Cahoot summary explicitly reports £0.00 gross interest
- **THEN** the result records zero as an observed amount, rather than a missing value

### Requirement: R2 Tax-year validation
The system SHALL require the summary's stated tax year to match the requested calculation tax year before its interest contributes to income.

#### Scenario: Different tax year
- **WHEN** the selected Cahoot summary states a different tax year
- **THEN** its amounts do not contribute to the requested year's UK savings income

### Requirement: R3 Unreadable figures
The system SHALL expose unreadable or missing account interest as an error and SHALL NOT interpret it as zero.

#### Scenario: Missing gross-interest cell
- **WHEN** an account row has no readable gross-interest value
- **THEN** the import reports an error identifying the affected account row

### Requirement: R4 Selectable UK savings source
The system SHALL run Cahoot only when its PDF is selected as an input to the UK savings pipeline.

#### Scenario: Cahoot selected
- **WHEN** a calculation selects UK savings with a Cahoot annual summary
- **THEN** the UK savings pipeline imports Cahoot and supplies its reported GBP interest to the income aggregate
