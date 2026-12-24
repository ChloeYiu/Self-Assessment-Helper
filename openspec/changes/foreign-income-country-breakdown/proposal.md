# Proposal

## Why

The calculator currently returns foreign savings and dividend totals without a dependable country breakdown. For 2025/26, smaller amounts of untaxed foreign interest and foreign dividends may be entered on the main SA100 return, while other circumstances require the SA106 Foreign pages. Either route needs a reviewable account of where the income arose. This gap was identified while preparing the next capital-gain pipeline.

## What Changes

- Retain country of origin and source evidence for foreign savings and dividends through calculation and reporting.
- Store a reviewed income-country code and evidence reference in the security config for supported corporate-fund dividends and ERI, starting with ACWI.
- Produce GBP category totals for the main return and a country breakdown for Foreign-page review from the same underlying contributions.
- Report a review issue when a source does not establish a country; do not infer it from currency or broker name.
- Review Citi, HSBC HK, JPMPI, and self-directed fund income for the information needed to assign country.

## Capabilities

### New Capabilities

- `foreign-income-country-reporting`: preserve country-specific foreign-income amounts and expose both aggregate and country views for the applicable filing route.

### Modified Capabilities

None. Existing source-import requirements remain; this adds a reporting contract across them.

## Impact

Affects foreign bank, managed investment, and self-directed investment result boundaries, income assembly, and the final calculation result. Complete this reporting contract before starting the capital-gain pipeline. It does not change capital-gain matching or authorize implementation.
