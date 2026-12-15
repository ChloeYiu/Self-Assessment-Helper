# Proposal: Citi foreign savings import

## Why

Citi Interest Booster and time-deposit documents contain interest from foreign accounts that must be included as foreign savings income in a UK Self Assessment calculation. The monthly Interest Booster statements for 2025/26 already exist locally, but the application has no path from those source records to `ForeignSavingsIncome`.

## What Changes

- Add a foreign-savings pipeline that initially imports Citi Interest Booster and time-deposit interest for 2025/26.
- Read only each selected account's Citi Transaction History table, preserving its headings. Identify dated Interest Booster entries whose description contains the word `Interest`, plus the literal `Interest` column in time-deposit rows. Retain each resulting amount, currency, transaction date, and Citi product type.
- Classify Citi account interest as foreign savings from its foreign account/provider, regardless of whether its recorded currency is GBP. Convert only non-GBP interest with the run's existing HMRC FX inputs, then contribute the result to `FOREIGN_SAVINGS` through `IncomeAssembler`.
- Record malformed statements, unrecognized Transaction History tables, unknown interest-row formats, unsupported account/currency data, and missing FX inputs as reviewable errors according to the agreed design. Duplicate-document and full-monthly-coverage checks are deferred until the source result carries statement-period metadata.

## Capabilities

### New Capabilities

- `foreign-savings-statement-import`: Import provider statement interest records into the foreign-savings calculation and its reviewable tax-calculation result.

### Modified Capabilities

None.

## Impact

The change introduces a top-level foreign-savings pipeline, a provider-specific Citi document importer, and a foreign-savings result handler in `IncomeAssembler`. It reuses the shared `Pdf` content type, a generic `PdfLayoutExtractor` for positioned text, `ForeignSaving`, and existing tax-year FX documents. A separate UK-savings pipeline will handle UK accounts later. This change does not alter the current self-directed or managed-investment pipelines, nor does it support other Citi account types or document formats beyond the supplied Interest Booster statements and time-deposit documents.
