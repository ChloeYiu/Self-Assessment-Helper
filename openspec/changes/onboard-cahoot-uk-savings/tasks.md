# Tasks

- [x] 1.1 Add UK savings pipeline input/result and register `UK_SAVINGS` in the pipeline catalog.
- [x] 1.2 Add Cahoot PDF mapping and importer for annual account-level gross-interest figures, including explicit zero.
- [x] 1.3 Add UK savings result assembly with tax-year and unreadable-field validation.
- [x] 1.4 Route the UK savings pipeline result through `IncomeAssembler` into `UkSavingsIncome`.
- [ ] 1.5 Run a manual flow against the supplied 2025/26 zero-interest PDF and a reviewed positive-interest fixture when available. Do not generate tests without an explicit request.

The supplied Cahoot PDF states 6 April 2025 to 5 April 2026 and has two £0.00 gross-interest cells. Page 1 holds the account rows; page 2 repeats headings as explanatory text. The existing PDF text extractor emits each amount line before that account's identifier lines.

Implementation evidence (2026-12-23): `CahootSummaryImporter` calls the shared `PdfTextExtractor` directly; `CahootSummaryMapper` reads the stated tax year and account rows; the source factory and pipeline run the selected Cahoot import; `UkSavingsResultAssembler` excludes a source with `ERROR` issues or a mismatched tax year; `IncomeAssembler` adds the GBP total to `UkSavingsIncome`. A direct pipeline run returned two account rows. A temporary in-memory replacement of the two interest cells with £123.45 and £67.89 returned both positive amounts. Removing one gross-interest cell produced `GROSS_INTEREST_UNAVAILABLE` and blocked the whole summary's contribution. A wrong-year run returned zero accounts, zero income, and `TAX_YEAR_MISMATCH`. The existing Maven suite passed (165 tests); no new tests were generated. A real positive-interest Cahoot statement is not yet available, so 1.5 remains open.
