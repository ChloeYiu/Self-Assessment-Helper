# Spec Delta

## ADDED Requirements

### Requirement: HSBC Hong Kong savings-interest statement import
The system SHALL import selected HSBC Hong Kong Savings and Foreign Currency Savings transaction-history tables as dated foreign-savings interest records. Each accepted `CREDIT INTEREST` row SHALL retain its statement account currency and credited amount.

#### Scenario: HKD Savings interest credit
- **WHEN** a supported HSBC HKD Savings transaction-history row has transaction details `CREDIT INTEREST`
- **THEN** the system returns one dated interest record in HKD using that row's deposit amount

#### Scenario: Foreign Currency Savings interest credit
- **WHEN** a supported HSBC Foreign Currency Savings table identifies a currency and has a `CREDIT INTEREST` row
- **THEN** the system returns one dated interest record in that table's stated currency using that row's deposit amount

#### Scenario: Unsupported HSBC table layout
- **WHEN** a selected HSBC statement does not contain a recognized Savings or Foreign Currency Savings transaction-history table with resolvable required columns
- **THEN** the system records an `ERROR` source issue, creates no interest record from that table, and continues processing other selected statements

#### Scenario: Non-interest transaction
- **WHEN** a recognized HSBC transaction-history table contains a row other than `CREDIT INTEREST`
- **THEN** the system does not create an interest record or an issue for that row

### Requirement: HSBC Time Deposit maturity recognition
The system SHALL recognize HSBC Time Deposits as deposit terms distinct from savings transaction credits. A deposit repeated in monthly statements SHALL contribute no interest until a matching maturity or redemption payout is confirmed. The resulting interest record SHALL use the actual credit date and currency, and a confirmed payout SHALL be counted once.

#### Scenario: Deposit appears before maturity
- **WHEN** the Time Deposits table shows a principal, rate, start date, maturity date, and projected `Principal + Interest` amount but no matching payout transaction
- **THEN** the system records no dated interest credit from that deposit

#### Scenario: Same deposit appears on multiple statements
- **WHEN** selected monthly statements repeat the same deposit number, account, currency, and start date
- **THEN** those appearances identify one deposit and do not create duplicate interest credits

#### Scenario: Confirmed maturity payout
- **WHEN** a subsequent statement shows a maturity or redemption credit that can be matched to a known deposit
- **THEN** the system emits one interest record using the actual credit date and the supported payout amount after excluding returned principal

### Requirement: Tax-year-safe HSBC foreign-savings contribution
The system SHALL include only HSBC interest credits dated within the requested tax year in the foreign-savings contribution. It SHALL classify each accepted HSBC Hong Kong account credit as foreign savings regardless of currency and use the existing run FX inputs only when GBP conversion is required.

#### Scenario: HSBC credit outside the selected tax year
- **WHEN** a selected HSBC statement contains a `CREDIT INTEREST` row outside the requested tax year
- **THEN** the row does not contribute to the foreign-savings result
