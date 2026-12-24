# Tasks

## 1. Establish country evidence and contract

- [ ] 1.1 Inspect the selected Citi, HSBC HK, JPMPI, and self-directed fund evidence for income-source country; record what each document establishes in design.md and verify every proposed assignment against a reviewed source. Resolve the two source-evidence questions before implementing country assignment.
  - Progress: The selected 2025/26 JPMPI overseas certificate (page 5) provides separate Ireland and Luxembourg totals and shows £0.00 Withholding Tax Credit for both. The existing mapper discards the country split. Citi, HSBC HK, and self-directed fund evidence still need review.
- [ ] 1.2 Define a country-aware foreign-income contribution and unresolved-country contract without implementation logic; verify its fields can represent separate sources in one category and preserve the existing aggregate total. Do not generate tests unless explicitly requested.
- [ ] 1.3 Review the full 2025/26 foreign-income mix and HMRC filing instructions before choosing SA100 or SA106. Check foreign interest and dividends against their separate limits, offshore-fund reported income, and relevant relief claims. Keep the route open until this review is complete.
- [ ] 1.4 Define source-specific country resolution with document evidence, including corporate versus tax-transparent funds; record the selected country and evidence reference on each contribution. Review ACWI's proposed `IRL` assignment against its issuer document and HMRC fund treatment before using it in a filing result. Do not infer from currency, exchange, broker, underlying holdings, or ISIN prefix alone.
- [ ] 1.5 Add reviewed `incomeCountryCode` and `incomeCountryEvidence` fields to the supported corporate-fund dividend configuration contract; distinguish this single-country path from transparent funds that require a source-level split. Do not generate tests unless explicitly requested.

## 2. Carry country through sources

- [ ] 2.1 Preserve verified account country through foreign-bank interest and FX conversion; verify the resulting GBP contributions retain source and country, including two accounts using the same currency. Update design.md with the final source rule. Do not generate tests unless explicitly requested.
- [ ] 2.2 Preserve verified income country through managed and self-directed dividend/savings sources; verify a combined provider total without country evidence remains unresolved rather than guessed. Update design.md with each source rule. Do not generate tests unless explicitly requested.
  - Progress: All current managed-investment income categories pass through typed source objects per imported pack. Dated foreign-bank interest uses `MonthlyForeignSaving` and its existing FX comparison; managed foreign interest uses `AnnualForeignSaving` with a provider-reported final GBP amount and no invented payment month or FX rate. `ForeignSavingsIncome` accepts both through `Saving`. Provider name, account ID, and filename remain in `JpmpiSourceResult` and are not carried through. The foreign sources do not yet carry country or evidence for country assignment, and JPMPI's mapper still combines country rows within each pack. The country requirement remains open.
  - Verification: The existing `ForeignSavingTest` was renamed for `MonthlyForeignSaving` with its test cases unchanged. `AnnualForeignSavingTest` now checks direct GBP return, aggregation with a monthly foreign source, and rejection of a null amount. The Maven suite passed after these additions. Country assignment remains untested because it is not implemented.
  - Follow-up: The managed-investment UK savings amount now uses a `LocalSaving` constructor for one provider-reported annual GBP total; the separate `ManagedTradeSaving` type and artificial account-reference key were removed. Existing account-level annual interest remains supported. This changes no country assignment.
  - Result-boundary update: `ForeignBankPipelineResult` now carries `List<Saving>` while its assembler still prepares `MonthlyForeignSaving`. The existing Maven suite and OpenSpec validation passed; no new test cases were added.

## 3. Assemble the filing view

- [ ] 3.1 Build foreign savings and dividend GBP entries by category and HMRC country code while retaining the existing category totals for the main-return view; verify resolved plus unresolved amounts reconcile to each aggregate and missing countries produce a review issue. Update the relevant OpenSpec records. Do not generate tests unless explicitly requested.
- [ ] 3.2 Run the existing Maven suite and a reviewed 2025/26 calculation flow; compare country entries with the selected source evidence and record results and remaining gaps in this file. Do not generate tests unless explicitly requested.
