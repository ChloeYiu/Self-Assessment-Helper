# Tasks

## 1. Positioned layout evidence

- [x] 1.1 Implement `PdfTextBox`, `PdfLayoutDocument`, and `PdfLayoutExtractor`; verified `PdfLayoutExtractorTest`, `mvn -q test`, and a local Citi September 2025 probe produced 262 positioned text boxes.

## 2. Provider-defined table extraction

- [x] 2.1 Implement table region, ordered column definition, left/right anchor, and tolerance value types; verified the Citi probe accepts the Interest Booster layout definition.
- [x] 2.2 Implement `PdfTableExtractor` to group visual rows and anchor-match body boxes into `TabularTable`; verified `PdfTableExtractorTest` and the local Citi September 2025 probe produced separate dates, description, reference, withdrawal, deposit, and balance cells.
- [x] 2.3 Return deduplicated `PdfTableIssueCode` values for unmatched and ambiguous boxes; verified `PdfTableExtractorTest` and `mvn -q test` succeed after removing per-box issue objects.

## 3. Provider adoption

- [ ] 3.1 Update the Citi mapper to select its table region and definition, call the generic extractor, and translate its issue codes; verify the supplied Citi mapper flow produces complete Transaction History tables for all selected statements.
- [ ] 3.2 Add a provider-specific HSBC table definition only when HSBC savings onboarding starts; verify its long FPS description remains in the description column.
