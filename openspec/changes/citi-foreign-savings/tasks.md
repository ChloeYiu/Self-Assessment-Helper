# Tasks

## 1. Savings pipeline contracts

- [x] 1.1 Scaffold the savings pipeline input, source-result contract, pipeline result, result assembler, and pipeline classes with signatures and Javadoc only; verified `mvn -q -DskipTests compile` succeeds.
- [x] 1.2 Scaffold the Citi transaction-table, savings-table, mapper, extractor, importer, and Citi source-result boundaries with signatures and Javadoc only; verified `mvn -q -DskipTests compile` succeeds.

## 2. Citi document mapping

- [x] 2.1 Adopt the generic components in the [PDF layout table extraction change](../pdf-layout-table-extraction/design.md): locate each Citi Transaction Activities body by its declared primary-row anchors, preserve description continuations, continue a marked table across pages, stop at the first non-continuation row that lacks the required date anchors, and translate generic issue codes into Citi issues. Citi supplies fixed targets because its table headers are not extractable. Verified `CitiStatementMapperTest` and `CitiStatementMapperFlow` on September 2025, October 2025, and April 2026 statements; the flow printed separate mapped columns, including October's HKD 4,743.71 time-deposit interest.
- [x] 2.2 Implement `ERROR` issue creation for unreadable documents, unrecognized Transaction History tables, and ambiguous layout boxes while allowing recognised tables to continue; unsupported row-shape detection remains incomplete. Verified `CitiStatementMapperTest` covers unreadable and unsupported-table errors; mapped representative statements produced no layout issue.

## 3. Savings fact extraction and source import

- [x] 3.1 Implement Interest Booster extraction for recognised Interest Booster rows whose description contains the word `Interest`; verified `CitiSavingsExtractorFlow` across the supplied Citi statement set returns 21 dated interest rows, all labelled `INTEREST_BOOSTER`.
- [x] 3.2 Implement time-deposit extraction from the literal `Interest` column in recognised maturity/redemption rows; verified `CitiSavingsExtractorFlow` maps the supplied October 2025 deposit `000002` to `2025-10-02`, HKD `4743.71`, and `FIXED_DEPOSIT` by matching its deposit number to the related Interest Booster transfer date.
- [x] 3.3 Implement `CitiSavingsSourceResult` and mapper-issue propagation; verified `CitiSavingsExtractorFlow` retains valid October interest rows and separately retains an unreadable PDF's `STATEMENT_UNREADABLE` `ERROR` issue in its source result.

## 4. Savings result assembly

- [ ] 4.1 Implement `SavingsResultAssembler` to apply tax-year filtering, duplicate and coverage validation, and existing FX wiring; verify a 2025/26 local flow reports the foreign-savings contribution and review issues.
- [ ] 4.2 Register the savings pipeline and route its pipeline result through the existing tax-calculation assembly; verify the tax-calculation flow can select savings when its registry input is supplied.
