# Design

## Context

For 2025/26, the [SA100 main return](https://assets.publishing.service.gov.uk/media/69c14d07cfa346b9d4704a8d/SA100-2026.pdf#page=5) has boxes for untaxed foreign interest up to £2,000 and foreign dividends up to £500. The [SA150 notes](https://assets.publishing.service.gov.uk/media/6a9ea8a5df4246cf45e469e0/SA150_Notes_2026.pdf#page=3) permit that simpler route when these are the only foreign income, subject to the notes; offshore-fund excess reported income and certain relief claims can require Foreign pages. The [SA150 interest notes](https://assets.publishing.service.gov.uk/media/6a9ea8a5df4246cf45e469e0/SA150_Notes_2026.pdf#page=6) still require the country name in SA100's additional information. The [SA106 notes](https://assets.publishing.service.gov.uk/media/69bbd6144c478213a823ce14/SA106_Notes_2026.pdf#page=7) use a three-letter country code and a separate row for each country. The £2,000 interest threshold alone does not determine the filing route.

The current `ForeignBankInterest` has date, amount, and currency but no country. `ForeignBankResultAssembler` groups credits by currency, so it can combine different countries that use the same currency. `MonthlyForeignSaving` has an unused public `country` field. JPMPI's mapper still reduces each pack to one amount per `IncomeType`. The managed-investment assembler now creates typed dividend, savings, and capital-gain sources from each pack instead of passing a map of GBP amounts to income assembly. Its foreign savings source is an `AnnualForeignSaving` holding a provider-reported final GBP amount. GBP is the amount currency, not its income country. `JpmpiSourceResult` retains provider name, account ID, and filename, but that identity and any country evidence are not yet carried into the income sources. Country rows already combined by the mapper cannot be recovered downstream. `IncomeResult` exposes aggregate category totals only. The self-directed dividend path retains a security while calculating, but its final foreign-dividend amount has no country entry.

## Goals / Non-Goals

**Goals:** Preserve source-specific country evidence, build reviewable GBP country entries for foreign savings and dividends, and derive the SA100 category totals and SA106 country view from the same amounts.

**Non-Goals:** Infer residence or source country from currency, broker headquarters, or an ISIN prefix; claim foreign-tax credit relief; change capital-gain matching.

## Decisions

### D001 — Assign country before income aggregation

Proposed: each foreign-income contribution carries its category, source identity, GBP amount, and HMRC country code or an explicit unresolved state. The source layer supplies country when its document establishes it; otherwise a caller must provide reviewed country information before a filing-ready breakdown is produced. This keeps `IncomeAssembler` from guessing after amounts have been merged. The alternative, attaching one country to `ForeignSavingsIncome` or `ForeignDividendIncome`, cannot represent multiple countries in one category.

Foreign savings now uses two source shapes. `MonthlyForeignSaving` accepts dated tax-year-period credits and compares monthly with yearly FX conversion where rates are available. `AnnualForeignSaving` accepts a provider-reported final GBP total for the tax year and returns it directly, without inventing a payment month or an FX rate. Both implement `Saving`, so `ForeignSavingsIncome` can sum them. `ForeignBankPipelineResult` exposes `List<Saving>` at its output boundary while its assembler still creates `MonthlyForeignSaving`. Neither shape establishes an income country. Country handling still requires source evidence and separate JPMPI country rows before aggregation.

### D002 — Preserve aggregate totals and a separate breakdown

Proposed: keep the current `IncomeResult` category total and add a country-level reporting view assembled from the same contributions. The aggregate supports the SA100 route when applicable; the country view supports SA106 and review of the SA100 country note. Validate that the sum of resolved and unresolved contribution amounts equals the category total. A missing country is an issue, not an automatic zero or an assigned location.

### D004 — Keep filing-route selection separate from the breakdown

Proposed: expose both views regardless of amount. Decide whether a specific run uses SA100 boxes or SA106 only after checking the complete foreign-income mix, the tax-year-specific limits, offshore-fund reported income, foreign tax/relief choices, and any other relevant circumstances. Do not use `foreignInterest <= £2,000` as a standalone routing rule. Exact box selection and filing-route automation remain open until the 2025/26 return and source evidence are reviewed.

### D005 — Resolve country from the income source, with evidence

Proposed evidence order for each contribution:

1. Use the country and country code stated on a provider's tax certificate or income schedule when the document identifies the particular income. The selected JPMPI pack supplies `IRL` and `LUX` rows, so keep those rows before summing.
2. For interest, use the jurisdiction of the income-bearing account established by its statement or account documents. A GBP balance in a foreign account does not become UK interest.
3. For a direct company dividend, use verified issuer/source-country information from the dividend voucher or issuer documents.
4. For an opaque corporate offshore fund's distribution or ERI, use the fund company that makes or is deemed to make the distribution. State Street's [ACWI key information document](https://www.ssga.com/library-content/kids?country=ie&documentType=kid&isin=IE00B44Z5B48&language=en_gb&ticker=spyy-gy#page=1) identifies ISIN `IE00B44Z5B48` as a share class of an Irish-incorporated investment company. [HMRC's offshore-fund manual](https://www.gov.uk/hmrc-internal-manuals/investment-funds/ifm13320) treats corporate-fund ERI, absent the bond-fund rule, as a distribution from a non-UK company. Together these support `IRL` for this ACWI ERI; this is an inference from the fund's legal structure and issuer evidence, not from the ISIN prefix. Do not split it across the countries of the shares inside ACWI.
5. A tax-transparent fund may require a source-level split. Do not apply the corporate-fund rule to it without reviewing its tax report. Where the evidence is missing or conflicting, retain an unresolved-country contribution and issue for review.

Retain source identity, document reference, chosen country, and the basis for that choice on each contribution before aggregation. Keep source-level entries available even when the filing view combines entries by country. Currency, exchange listing, broker location, and the underlying portfolio's country weights are not country-of-income evidence for a corporate fund.

### D006 — Keep the reviewed ACWI country in security configuration

Proposed: add `incomeCountryCode` and `incomeCountryEvidence` under `dividendCalculationMethod` in `config/security-configs.yaml` for supported corporate-fund dividends and ERI. ACWI would use `IRL` and a reference to its State Street key information document. `SecurityConfig` and `SecurityConfigs` would expose and parse those values; the self-directed dividend path would attach them to the ACWI contribution before aggregation. The field names describe the country of the income being reported, not the trading currency or the fund's underlying portfolio. A missing or invalid code remains an issue and must not default from the ISIN prefix. A tax-transparent fund or a security with income arising in multiple countries needs a different, source-level breakdown; one config code must not flatten it.

Proposed configuration shape (documentation only; no parser or YAML change yet):

```yaml
dividendCalculationMethod:
  type: NON_UK_ACCUMULATING_FUND
  eriReportFormat: SSGA_SPDR_UK_REPORTABLE_INCOME
  incomeCountryCode: IRL
  incomeCountryEvidence: https://www.ssga.com/library-content/kids?country=ie&documentType=kid&isin=IE00B44Z5B48&language=en_gb&ticker=spyy-gy
```

### D003 — Review each source's evidence

Citi and HSBC HK bank interest should use the location of the income-bearing account, not HKD/USD/GBP currency or the bank's corporate home. Self-directed fund income should use verified fund/income-source metadata, not the IBKR account location. The selected 2025/26 JPMPI tax pack has an overseas certificate on page 5 that separates Ireland and Luxembourg income, and its detailed schedules repeat those country codes. The current `JpmpiMapper` reads combined summary amounts and loses that split. Managed-investment foreign dividend and interest use one source object per pack, which keeps separate packs distinct but does not restore the country rows. The certificate's Withholding Tax Credit column shows £0.00 for both countries. Preserve the country evidence when changing the mapper; a future nonzero foreign-tax amount would need separate review before any relief calculation. Other source assignments remain unresolved until their evidence is checked.

## Inputs, outputs, side effects, and errors

| Item | Proposed behavior |
| --- | --- |
| Inputs | Foreign source facts, verified country metadata where the document is insufficient, existing FX data |
| Outputs | Existing GBP income totals, GBP country entries, and unresolved contributions for either filing view |
| Side effects | Read selected source/configuration evidence; no new external write |
| Validation | HMRC country code is recognized; country entries reconcile with aggregate totals |
| Errors | Missing or ambiguous country produces a review issue and no guessed country row |

## Risks / Trade-offs

- A provider-reported annual total may not contain a country split. Preserve it as unresolved until evidence or a reviewed allocation is available.
- Country of income can differ from broker location and transaction currency. Source-specific validation is required.

## Source-evidence questions to resolve before country assignment

- JPMPI country evidence: page 5 of the selected 2025/26 annual tax pack separates Ireland and Luxembourg; preserve those rows rather than assigning the whole provider total to one country.
- For each self-directed fund beyond ACWI, which issuer or fund report establishes its legal form and income-source country? Transparent funds need separate treatment.
- Does the selected 2025/26 income include reportable offshore-fund income, foreign tax/relief claims, or other items that require SA106 despite interest below £2,000? Confirm foreign-dividend amount separately against its £500 main-return limit.

## Implemented source shapes — annual and dated foreign savings

`MonthlyForeignSaving` and `AnnualForeignSaving` each implement `Saving`. The first holds dated credits in their source currency and applies the existing monthly-versus-yearly FX comparison. The second holds one provider-reported **final GBP** amount for a tax year and returns it directly. The annual source does not accept a source-currency amount, a synthetic monthly payment, or an FX rate. Separate objects prevent annual and dated entries from being mixed within one source. `ForeignSavingsIncome` sums either source type. Assigning an income country remains separate and unresolved; a GBP amount alone provides no country evidence.

## Income assembly boundary

`TaxPipelineResult` now defines source-list accessors for UK and foreign dividends, UK and foreign savings, and capital gains. Each defaults to an empty list; existing result records expose their populated lists through matching record accessors. `IncomeAssembler.add` routes every supplied source to its matching income aggregate and collects the result's issues. It no longer maintains a concrete-result-type handler map, so a new result type can contribute sources through this contract without an assembler registration. An empty result contributes no income. The assembler rejects a null result, while source lists and their contents remain the result producer's responsibility. This routing change does not assign an income country or alter the proposed country-level reporting contract above.
