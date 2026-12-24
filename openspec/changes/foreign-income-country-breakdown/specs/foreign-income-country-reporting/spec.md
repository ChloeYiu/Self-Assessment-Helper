# Spec Delta

## Purpose

Keep foreign-income country evidence and GBP amounts available by income type and country so a UK Self Assessment filer can review the aggregate main-return amounts and the country-specific Foreign-page amounts.

## ADDED Requirements

### Requirement: R1 Preserve country of origin
The system SHALL retain the country where each foreign savings or dividend contribution arose, with its source evidence, before combining contributions into filing-category totals.

#### Scenario: Two countries contribute to one income category
- **WHEN** selected sources contribute foreign savings income arising in two countries
- **THEN** the calculation retains two country-specific contributions as well as their combined foreign-savings total

### Requirement: R2 Country-specific GBP breakdown
The system SHALL provide a GBP breakdown of foreign savings and foreign dividends by income category and three-letter HMRC country code, without changing the corresponding aggregate income totals.

#### Scenario: Same country from multiple sources
- **WHEN** two sources contribute to the same foreign-income category and country
- **THEN** the country amount includes both contributions and the aggregate category total remains their sum

### Requirement: R4 Support both filing views
The system SHALL expose category totals and country-specific contributions from the same calculated foreign-income amounts, without choosing a filing route solely because foreign interest is at or below £2,000.

#### Scenario: Small foreign-income amounts
- **WHEN** calculated untaxed foreign interest is at or below £2,000
- **THEN** the result retains both its aggregate foreign-interest amount and its country breakdown for review of the applicable SA100 or SA106 route

### Requirement: R3 Unresolved country
The system SHALL expose a review issue when a foreign-income source does not establish a country and SHALL NOT infer country from currency or intermediary provider name.

#### Scenario: Provider pack gives only one combined foreign-dividend total
- **WHEN** a selected provider pack gives foreign-dividend income without enough country information to split it
- **THEN** the result identifies the amount as unresolved and does not silently assign it to a country

### Requirement: R5 Evidence-based country assignment
The system SHALL retain the source and reviewed evidence used for each foreign-income country assignment. For a corporate offshore fund's dividend or ERI, it SHALL use the verified fund entity as the income source rather than distribute the amount among the countries of the fund's underlying holdings.

#### Scenario: ACWI has holdings across many markets
- **WHEN** an ACWI ERI contribution is calculated from its Irish corporate fund share class
- **THEN** the contribution records the reviewed Irish fund evidence and one Ireland country assignment, rather than separate assignments for each underlying market

### Requirement: R6 Configured income country for supported corporate funds
The system SHALL read a reviewed income-country code and evidence reference from security configuration for supported corporate-fund dividends and ERI and carry them with the resulting contribution. It SHALL flag missing or invalid country configuration instead of inferring a code from the ISIN, trading currency, broker, or underlying holdings.

#### Scenario: Configured ACWI ERI country
- **WHEN** ACWI ERI is prepared with a reviewed `IRL` income-country code and State Street evidence reference in its security configuration
- **THEN** the resulting foreign-dividend contribution retains `IRL` and the evidence reference for reporting review
