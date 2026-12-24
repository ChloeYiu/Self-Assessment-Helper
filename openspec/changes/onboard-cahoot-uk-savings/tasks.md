# Tasks

- [x] 1.1 Add UK savings pipeline input/result and register `UK_SAVINGS` in the pipeline catalog.
- [x] 1.2 Add Cahoot PDF mapping and importer for annual account-level gross-interest figures, including explicit zero.
- [x] 1.3 Add UK savings result assembly with tax-year and unreadable-field validation.
- [x] 1.4 Route the UK savings pipeline result through `IncomeAssembler` into `UkSavingsIncome`.
- [ ] 1.5 Run a manual flow against the supplied 2025/26 zero-interest PDF and a reviewed positive-interest fixture when available. Do not generate tests without an explicit request.

The supplied Cahoot PDF states 6 April 2025 to 5 April 2026 and has two £0.00 gross-interest cells. Page 1 holds the account rows; page 2 repeats headings as explanatory text. The existing PDF text extractor emits each amount line before that account's identifier lines.

Implementation evidence (2026-12-23): `CahootSummaryImporter` calls the shared `PdfTextExtractor` directly; `CahootSummaryMapper` reads the stated tax year and account rows; the source factory and pipeline run the selected Cahoot import; `UkSavingsResultAssembler` excludes a source with `ERROR` issues or a mismatched tax year; `IncomeAssembler` adds the GBP total to `UkSavingsIncome`. A direct pipeline run returned two account rows. A temporary in-memory replacement of the two interest cells with £123.45 and £67.89 returned both positive amounts. Removing one gross-interest cell produced `GROSS_INTEREST_UNAVAILABLE` and blocked the whole summary's contribution. A wrong-year run returned zero accounts, zero income, and `TAX_YEAR_MISMATCH`. The existing Maven suite passed (165 tests) before Cahoot unit tests were added. A real positive-interest Cahoot statement is not yet available, so 1.5 remains open.

Unit-test evidence (2026-12-23): controlled `PdfTextDocument` and in-memory PDF fixtures cover the Cahoot mapper and importer; assembler and pipeline tests cover matching years, excluded invalid summaries, and selected-source routing; `IncomeAssemblerTest` covers the UK savings income handoff. A clean Maven run passed 174 tests with no failures or errors. These tests do not depend on private statement files or network access. The generated PDF has a positive-interest example, but task 1.5 still requires a reviewed real positive-interest statement when one is available.

Manual-flow progress (2026-12-23): `TaxCalculatorFlow` now owns the local PDF paths and builds a request that includes Cahoot for 2025/26; `TaxCalculationRequest` holds only the supplied tax year and pipeline inputs. A full run initially stopped at IBKR with Flex error `1012` (expired token). After updating the token, the user reported that the flow works. A reviewed real positive-interest Cahoot statement is still unavailable, so task 1.5 remains open.

Income-assembly update (2026-12-24): `UkSavingsResultAssembler` turns each accepted account row into a `LocalSaving` source with its annual GBP interest. `LocalSaving` now accumulates annual amounts in one `annualIncome` value; account references remain in the account rows of `UkSavingsPipelineResult`, alongside its sources and review total. `IncomeAssembler` calls `UkSavingsIncome.addSource` for each prepared source, matching the other pipeline handoffs. No new test cases were added. Task 1.5 remains open.

Result-boundary update (2026-12-24): `UkSavingsPipelineResult` now exposes prepared sources as `List<Saving>` while the assembler continues to create `LocalSaving`. The existing Maven suite and OpenSpec validation passed; no new test cases were added. Task 1.5 remains open.

Annual-saving test update (2026-12-24): `LocalSavingTest` now checks that a constructor-supplied annual GBP amount and a later `addAnnualIncome` amount are added once each. The Maven suite passed. Task 1.5 remains open.
