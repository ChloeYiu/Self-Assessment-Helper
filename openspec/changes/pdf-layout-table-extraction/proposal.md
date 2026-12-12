# Proposal: PDF layout table extraction

## Why

Citi and HSBC statements present transaction data as visual tables. Flat PDF text extraction loses the separate columns needed to distinguish descriptions from numeric values. The Citi foreign-savings change first exposed this gap, but the layout capability belongs below any single provider pipeline.

## What Changes

- Add a reusable PDF layout layer that returns positioned text boxes from a `Pdf`.
- Add a generic table extractor that maps positioned body text to provider-declared columns using left or right anchor positions and an empirical tolerance.
- Keep provider document structure, column targets, continuation handling, and tax meaning outside the generic layer.
- Record generic extraction conditions as deduplicated issue codes for provider mappers to translate into application `Issue` values.

## Capabilities

### New Capabilities

- `pdf-layout-table-extraction`: Convert positioned PDF text into provider-defined logical tables without interpreting provider tax facts.

### Modified Capabilities

None.

## Impact

The capability introduces reusable classes under `com.helper.util.pdf.layout`. Citi savings will use it first; HSBC and later statement importers may provide their own table definitions. It does not change the `Pdf` content model, existing line-only PDF text extraction, tax calculations, or user-facing pipeline selection.
