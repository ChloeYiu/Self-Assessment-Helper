# foreign-savings-statement-import Specification

## Purpose

Import reviewable foreign bank-statement interest into a UK Self Assessment foreign-savings result without treating missing or malformed source data as zero income.

## Requirements

### Requirement: Citi Interest Booster and time-deposit document import
The system SHALL import selected Citi Interest Booster and time-deposit **Transaction History** tables as dated interest records, retaining each credit's currency and product type. The mapper SHALL preserve table headings where the PDF exposes them and map values from PDF layout evidence. It SHALL match each body value to a provider-defined target x position using the declared `LEFT` or `RIGHT` body attachment edge and an empirical table-specific tolerance; for a time deposit, the extractor SHALL read the literal `Interest` field from the relevant row.

#### Scenario: Recognized Citi interest credits
- **WHEN** a selected statement contains a supported Interest Booster transaction whose description contains the whole word `Interest`
- **THEN** the system returns one dated interest record with its account currency and product type `INTEREST_BOOSTER`

#### Scenario: Recognized time-deposit interest
- **WHEN** a selected Citi Transaction History table has a time-deposit maturity or redemption row with a literal `Interest` value
- **THEN** the system returns one dated interest record from that value with its literal `C.C.Y` currency and product type `FIXED_DEPOSIT`

#### Scenario: Time deposit has no interest value
- **WHEN** a selected Citi Transaction History table has a time-deposit maturity or redemption row without a literal `Interest` value
- **THEN** the system records a review-required source issue and does not infer income from balances, rates, booking details, or redemption amounts

#### Scenario: Unsupported statement or transaction layout
- **WHEN** a selected PDF is not a supported Citi Interest Booster statement or an expected interest row cannot be parsed
- **THEN** the system records an `ERROR` source issue, does not silently create an amount for that row, and continues reviewing other recognised tables

#### Scenario: Unrecognized Transaction History table
- **WHEN** a Transaction History section contains a table with an unknown heading or unsupported required-column shape
- **THEN** the system records an `ERROR` source issue, creates no savings rows from that table, and continues importing other recognised tables

#### Scenario: Long left-attached description
- **WHEN** a recognised transaction description begins in its declared left-attached column but extends visually across a later numeric column
- **THEN** the mapper retains it in the description column and does not infer an amount from the overlap

#### Scenario: Ambiguous layout match
- **WHEN** a transaction box has no matching declared anchor within the table definition's tolerance, or equally matches more than one column
- **THEN** the mapper records an `ERROR` source issue and does not silently assign the box to a column

### Requirement: Tax-year-safe Citi foreign savings contribution
The system SHALL include only Citi interest credits dated within the requested tax year in the foreign-savings contribution. It SHALL classify interest from a Citi foreign account as foreign savings regardless of its recorded currency, and use the existing run FX inputs only when conversion to GBP is required.

#### Scenario: Citi credits inside and outside the requested year
- **WHEN** selected statements contain Citi interest credits both inside and outside the requested tax year
- **THEN** only the in-tax-year credits contribute to the foreign-savings result in their recorded currency

#### Scenario: Required FX input is unavailable
- **WHEN** accepted in-tax-year Citi interest requires foreign-savings conversion and the required existing FX input is unavailable
- **THEN** the calculation records the failure and does not report an unconverted foreign-currency amount as GBP income

#### Scenario: GBP interest from a foreign account
- **WHEN** a Citi foreign-account interest credit is already recorded in GBP
- **THEN** the system includes it in the foreign-savings result without applying an FX conversion

### Requirement: Review incomplete statement evidence
The system SHALL identify a missing literal time-deposit `Interest` value that could omit an in-tax-year interest credit. Duplicate Citi-document detection and monthly Interest Booster coverage checks are deferred until a source result carries statement-period metadata.

#### Scenario: Statement-period metadata is unavailable
- **WHEN** an imported Citi source result does not carry statement start and end dates
- **THEN** the system filters dated interest credits by the requested tax year without claiming to validate duplicate documents or complete monthly coverage


### Requirement: Foreign-savings result integration
The system SHALL add valid Citi foreign-savings contributions and their issues through the `FOREIGN_BANK` source pipeline to the completed tax-calculation result under `FOREIGN_SAVINGS`. A future `UK_SAVINGS` pipeline SHALL handle UK-bank interest separately.

#### Scenario: Valid Citi savings run
- **WHEN** valid Citi statements and required FX inputs are supplied for a selected tax year
- **THEN** the tax-calculation result includes the Citi contribution in `FOREIGN_SAVINGS` and retains its issues
