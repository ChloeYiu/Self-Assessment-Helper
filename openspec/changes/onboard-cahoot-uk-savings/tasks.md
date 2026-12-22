# Tasks

- [ ] 1.1 Add UK savings pipeline input/result and register `UK_SAVINGS` in the pipeline catalog.
- [ ] 1.2 Add Cahoot PDF mapping and importer for annual account-level gross-interest figures, including explicit zero.
- [ ] 1.3 Add UK savings result assembly with tax-year and unreadable-field validation.
- [ ] 1.4 Route the UK savings pipeline result through `IncomeAssembler` into `UkSavingsIncome`.
- [ ] 1.5 Run a manual flow against the supplied 2025/26 zero-interest PDF and a reviewed positive-interest fixture when available. Do not generate tests without an explicit request.

Planning evidence: supplied Cahoot PDF states 6 April 2025 to 5 April 2026 and has two £0.00 gross-interest cells. No source implementation has begun.

Implementation progress: `UkSavingsPipelineInput`, `UkSavingsPipelineResult`, `UkSavingsAccountInterest`, source-type/input shells, and catalog registration compile. `UkSavingsPipeline.run` deliberately remains unimplemented under the repository's new-class scaffolding rule, so 1.1 is still open. No PDF mapping or calculation logic has been added.

Next-stage scaffolding: Cahoot PDF provider, text mapper, provider input/result, source-result contract, and importer signatures are present. The mapper follows JPMPI's `PdfTextDocument` to source-result shape; account rows remain a list in the source result. Their method bodies have no parsing or mapping logic, so 1.2 remains open.

Assembler scaffolding: `UkSavingsResultAssembler` now declares the tax-year and source-result inputs and the final result type. Its method body is unimplemented, so 1.3 remains open.

Remaining shells: `CahootUkSavingsSource` and `CahootUkSavingsSourceFactory` now declare source-flow creation and import. `IncomeAssembler` recognizes `UkSavingsPipelineResult` and has an unimplemented handler. The new source flow, factory, UK savings pipeline, and income handler still require logic, so 1.1, 1.2, and 1.4 remain open.
