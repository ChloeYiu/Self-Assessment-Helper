# Tasks

The completed items below cover savings transaction rows only. Time Deposits were missed in the original scope and are tracked separately below; the HSBC source is not complete for matured deposits.

## 1. HSBC statement ingestion

- [x] 1.1 Add the HSBC HK source input, table names, issue codes, and source-result types; verify `mvn -q -DskipTests compile` succeeds.
  - Evidence: Added the four type-boundary files under `pipeline/foreignbank/hsbchk` and `ingestion/transaction/hsbchk`; `mvn -B -q -DskipTests compile` passed.
- [x] 1.2 Investigate the supplied HSBC PDFs to decide how merged foreign-currency transaction boxes should be mapped.
  - Evidence: Inspected all 12 PDFs with `PdfLayoutExtractor`. All 12 HKD interest rows had separate details and deposit boxes. Nine PDFs had a Foreign Currency Savings section; the only foreign-currency interest row, `CREDIT INTEREST 6.47`, had one box from x=127.4 to x=375.5. Other foreign-currency deposits and withdrawals showed the same merged-box pattern. D001 records the HSBC mapper rule.
- [x] 1.3 Implement the HSBC statement mapper using separate Savings and Foreign Currency Savings table definitions, including the validated merged-box rule; verify the mapper reads the supplied `files/hsbchk` documents without creating facts from unresolved tables.
  - Evidence: `HsbcHkStatementMapper` mapped all 12 supplied PDFs, producing 12 HKD tables and nine Foreign Currency Savings tables with no layout issues. The 27 December row mapped to details `CREDIT INTEREST` and Deposit `6.47`. Unresolved headers, currencies, and merged boxes create source issues rather than mapped interest rows.
- [x] 1.4 Implement the HSBC interest extractor and importer so only dated `CREDIT INTEREST` deposits become provider-neutral interest facts; verify the 2025/26 statements expose HKD and USD facts with their stated account currencies.
  - Evidence: Manual source import of all 12 PDFs emitted 11 HKD interest credits and one USD credit dated 27 December 2025, with no other transaction rows emitted.

## 2. Foreign-bank pipeline integration

- [x] 2.1 Add `HSBC_HK` to the foreign-bank source type and register an `HsbcHkForeignBankSourceFactory`; verify a `ForeignBankPipelineInput` can select HSBC HK without changing Citi selection.
  - Evidence: `ForeignBankPipeline` registers Citi and HSBC HK separately; the existing Citi mapper/importer checks still pass in the full Maven suite.
- [x] 2.2 Add HSBC HK documents to the local default foreign-bank input; verify the tax-calculator flow includes its in-tax-year foreign-savings contribution and retains source issues.
  - Evidence: `TaxCalculationRequest.defaultFor(2025/26)` now selects both bank sources. The complete `TaxCalculatorFlow 2025` run returned FOREIGN_SAVINGS gross income GBP 582.84 and retained its three existing IBKR informational issues. Manual HSBC import confirmed all 12 dated credits are in the requested tax year.

## 3. Validation and records

- [x] 3.1 Run `mvn -q test` and `openspec validate --change onboard-hsbc-hk-foreign-bank`; record results in this task file.
  - Evidence: Initial `mvn -B test` passed 153 existing tests with zero failures or errors. OpenSpec validation passed after implementation records were updated. After the user requested tests, synthetic HSBC mapper, interest-extractor, statement-importer, source-deduplication, and shared `PdfVisualRow` cases were added. HSBC mapper and interest-extractor manual flow classes were also added. Running both against all 12 local PDFs produced 29 mapped tables, 12 extracted interest rows, and zero issues.
- [x] 3.2 Update the task evidence and design if implementation reveals a material HSBC layout difference; verify the final architecture and completed work remain consistent.
  - Evidence: D001 records the merged-box rule and Time Deposit layout; D004 records section dispatch. The design diagram names the Citi-parallel HSBC layout, mapping-result, transaction-table, interest-table, importer, and source-result boundaries.

## 4. HSBC Time Deposits

- [x] 4.1 Map Time Deposits as a table separate from HKD and Foreign Currency Savings transaction tables; retain one row for each deposit repeated across monthly statements without adding projected interest to confirmed income.
  - Evidence: `HsbcHkStatementMapper` maps Time Deposits to a `TabularTable`; `HsbcHkStatementImporter` retains the rows, and `HsbcHkForeignBankSource` deduplicates by deposit number, currency, and start date within the selected HSBC source input. A one-off local run over all 12 supplied PDFs found one retained row (`0001`, USD, 9 September 2025 start, 9 September 2026 maturity, USD 129,339.00 principal, USD 133,666.47 projected total), 12 posted savings-interest credits, and zero HSBC issues. A later user-requested mapper test covers the Time Deposit table; no deposit-specific production object was added.
- [ ] 4.2 Obtain a post-maturity or redemption statement and identify the actual HSBC payout row, date, and deposit-reference format. The supplied deposit matures on 9 September 2026, after the supplied 2025/26 statements.
- [ ] 4.3 Match a confirmed payout to its deposit terms and emit one interest fact for its actual credit date and currency. Do not use the projected `Principal + Interest` amount as a credit without payout evidence.
- [ ] 4.4 Verify the 2025/26 flow remains unchanged for this unmatured deposit, and verify the future maturity flow when a post-maturity statement is available. Do not add tests unless explicitly requested.
