# Tasks

## 1. Foreign-savings pipeline contracts

- [x] 1.1 Scaffold the foreign-savings pipeline input, source-result contract, pipeline result, result assembler, and pipeline classes with signatures and Javadoc only; verified `mvn -q -DskipTests compile` succeeds.
- [x] 1.2 Scaffold the Citi transaction-table, savings-table, mapper, extractor, importer, and Citi source-result boundaries with signatures and Javadoc only; verified `mvn -q -DskipTests compile` succeeds.

## 2. Citi document mapping

- [x] 2.1 Adopt the generic components in the [PDF layout table extraction change](../pdf-layout-table-extraction/design.md): locate each Citi Transaction Activities body by its declared primary-row anchors, preserve description continuations, continue a marked table across pages, stop at the first non-continuation row that lacks the required date anchors, and translate generic issue codes into Citi issues. Citi supplies fixed targets because its table headers are not extractable. Verified `CitiStatementMapperTest` and `CitiStatementMapperFlow` on September 2025, October 2025, and April 2026 statements; the flow printed separate mapped columns, including October's HKD 4,743.71 time-deposit interest.
- [x] 2.2 Implement `ERROR` issue creation for unreadable documents, unrecognized Transaction History tables, and ambiguous layout boxes while allowing recognised tables to continue; unsupported row-shape detection remains incomplete. Verified `CitiStatementMapperTest` covers unreadable and unsupported-table errors; mapped representative statements produced no layout issue.

## 3. Savings fact extraction and source import

- [x] 3.1 Implement Interest Booster extraction for recognised Interest Booster rows whose description contains the word `Interest`; `CitiSavingsExtractorTest` verifies two dated, currency-aware Interest Booster rows.
- [x] 3.2 Implement time-deposit extraction from the literal `Interest` column in recognised maturity/redemption rows; `CitiSavingsExtractorTest` verifies the supplied October 2025 deposit `000002` maps to `2025-10-02`, HKD `4743.71`, and `FIXED_DEPOSIT` by matching its deposit number to the related Interest Booster transfer date.
- [x] 3.3 Implement `CitiForeignSavingsSourceResult` and mapper-issue propagation; `CitiStatementImporterTest` verifies valid facts are packaged and an unreadable PDF's `STATEMENT_UNREADABLE` `ERROR` issue is retained.

## 4. Foreign-savings result assembly

- [x] 4.1 Rename the scaffolded generic savings contracts to foreign-savings contracts, then implement `ForeignSavingsResultAssembler` to apply tax-year filtering and existing FX wiring. Verified `TaxCalculatorFlow 2025` reports `FOREIGN_SAVINGS grossIncome=576.68` with no Citi issues. Duplicate-document and monthly-coverage validation are deferred until source results carry statement-period metadata.
- [x] 4.2 Register `FOREIGN_SAVINGS` and route its pipeline result through the existing tax-calculation assembly; reserve `UK_SAVINGS` for its later dedicated pipeline. Verified `TaxCalculatorFlow 2025` loads the Citi PDFs through the registry and completes the foreign-savings result.
