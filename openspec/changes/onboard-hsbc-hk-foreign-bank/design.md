# Design

## Context

See [proposal.md](proposal.md). `ForeignBankPipeline` already dispatches independently selected provider sources and assembles their shared `ForeignBankSourceResult` values. `PdfLayoutExtractor` supplies positioned text boxes and `PdfTableExtractor` maps boxes into a provider-declared table definition. The supplied HSBC Hong Kong eStatements contain three distinct layouts: HKD Savings, Foreign Currency Savings, and Time Deposits.

## Goals / Non-Goals

**Goals:**

- Add HSBC HK as a foreign-bank source without changing Citi behavior.
- Import transaction-history `CREDIT INTEREST` records from supported HKD and foreign-currency savings accounts, and recognize Time Deposits as a separate table of deposit terms.
- Preserve date, account currency, and credit amount before the existing assembler applies tax-year filtering and FX conversion.

**Non-Goals:**

- Count projected Time Deposit interest as a posted credit, or infer a payout without a matching maturity transaction.
- Validate statement completeness, deduplicate overlapping statements, or support other HSBC regions and account layouts.

## Decisions

### D001 - Distinguish two savings transaction tables from Time Deposits

HKD Savings uses `Date`, `Transaction Details`, `Deposit`, `Withdrawal`, and `Balance`. Foreign Currency Savings adds a leading `CCY` column. The mapper will use two separate table definitions, both driven by the positions of their own headings. The account-section parser supplies fixed `HKD` for the HKD table and reads the leading currency for each Foreign Currency Savings row.

The supplied statements show that HSBC Foreign Currency Savings often puts a transaction description and a numeric amount in one `PdfTextBox`, even though they appear in separate visible columns. The mapper handles this within the foreign-currency table definition: it separates a trailing numeric amount when the box starts at the details anchor and ends at the expected Deposit, Withdrawal, or Balance anchor. A `CREDIT INTEREST` row must resolve to a Deposit amount; a missing or ambiguous amount produces a layout issue. The HKD Savings interest rows already have separate description and deposit boxes and use ordinary column mapping. The mapper stops an HKD Savings table when the following `HKD Current` account section begins.

In the 12 supplied statements, all 12 HKD interest credits have separate positioned boxes. Nine statements contain a Foreign Currency Savings section, and one contains a foreign-currency interest credit: `CREDIT INTEREST 6.47` on 27 December. Its combined box starts at x=127.4 (details) and ends at x=375.5 (Deposit); the balance is a separate box at x=512.6–525.7. Other foreign-currency deposit and withdrawal rows also combine description and amount, so the rule belongs to the HSBC foreign-currency table mapper rather than a single interest-row special case.

Time Deposits is a third, incompatible layout: it describes a deposit instrument and its maturity rather than a posted savings transaction. Follow Citi's stage boundary: `HsbcHkStatementMapper` maps each account section to an `HsbcHkTransactionTable` in `HsbcHkStatementMappingResult`; `HsbcHkStatementImporter` retains the Time Deposit table rows; `HsbcHkForeignBankSource` deduplicates them across selected PDFs. `HsbcHkTableLayouts` owns the supported table types and derives column anchors from printed header boxes, including Time Deposits. No HSBC deposit-specific object is needed before payout matching exists. The mapper combines HSBC's two printed date lines into separate raw start-date and maturity-date cells but does not parse dates, amounts, or tax facts. Within one selected HSBC source input (currently treated as one account), identify a deposit across monthly statements by deposit number, currency, and start date. If a repeated identity has different principal, maturity date, or projected total, retain the first version and emit an `ERROR` issue. Its start date is when the deposit was placed; its maturity date indicates when to look for a payout. The table's `Interest` value is a rate (the supplied deposit says `3.300000%`), while `Principal + Interest` is a projected maturity total, not an interest credit.

The supplied statements repeat deposit `0001`, USD principal `129,339.00`, start `9 Sep 2025`, maturity `9 Sep 2026`, and projected total `133,666.47`. Its projected interest can be calculated from the retained row as `133,666.47 - 129,339.00 = 4,327.47` USD, but the current code does not create a separate projection object. If the deposit terms prohibit access to the interest until maturity and the amount is paid as shown, the interest belongs to the UK 2026/27 tax year, in September 2026. Since the supplied statements end before maturity, they cannot confirm whether interest was available earlier, whether the term changed, or the final payout. Do not add the projected amount to the final tax total without payout or contract evidence. A later statement should match a maturity or redemption credit once. The exact HSBC post-maturity transaction wording is still unverified.

The current interest extractor accepts only `CREDIT INTEREST` rows and uses their deposit value. It produces an `HsbcHkInterestTable` with normalized date, amount, and currency columns, like Citi's interest table. `HsbcHkSourceResult` retains deduplicated Time Deposit table rows and exposes the normalized interest table through the shared `interestCredits()` method; the foreign-bank income assembler still consumes confirmed interest credits only. Time Deposit payout matching is pending evidence from a post-maturity statement; it must not derive confirmed earned interest from balances, rates, or projected terms alone.

**Alternative considered:** change the shared PDF layout extractor to split every text run using character gaps. This would affect Citi and other consumers, and the supplied HSBC evidence only requires a known foreign-currency table rule.

### D002 - Keep HSBC ingestion inside its provider source

`HsbcHkForeignBankSource` will own the HSBC mapper, interest extractor, and importer. It returns `HsbcHkSourceResult`, which implements the existing foreign-bank source-result contract. `ForeignBankPipeline` remains responsible only for selecting the source and passing shared results to `ForeignBankResultAssembler`.

HSBC follows Citi's existing source structure. The provider-specific difference is only how it maps the statement and selects interest rows.

| Stage | Citi | HSBC HK |
| --- | --- | --- |
| Selected input | `CitiForeignBankSourceInput` | `HsbcHkForeignBankSourceInput` |
| Source | `CitiForeignBankSource` | `HsbcHkForeignBankSource` |
| Mapper | `CitiStatementMapper` | `HsbcHkStatementMapper` |
| Layout definitions | `CitiTableLayouts` | `HsbcHkTableLayouts` |
| Mapped table and result | `CitiTransactionTable`, `CitiStatementMappingResult` | `HsbcHkTransactionTable`, `HsbcHkStatementMappingResult` |
| Supported tables | Interest Booster and Time Deposit | HKD Savings, Foreign Currency Savings, and Time Deposits |
| Interest selection | Citi-specific Interest Booster and time-deposit rules | Exact `CREDIT INTEREST` transaction rows; Time Deposit rows retained for future payout matching |
| Normalized interest table | `CitiInterestTable` | `HsbcHkInterestTable` |
| Currency | Account heading or `C.C.Y` field | HKD section or Foreign Currency Savings `CCY` field |
| Importer and result | `CitiStatementImporter` and `CitiSourceResult` | `HsbcHkStatementImporter` and `HsbcHkSourceResult` |
| Pipeline output | `ForeignBankInterest` | `ForeignBankInterest` |

```mermaid
%%{init: {"flowchart": {"curve": "linear"}} }%%
flowchart TD
    Input(["ForeignBankPipelineInput.java<br/>selected provider PDF groups"])
    Result(["ForeignBankPipelineResult.java<br/>foreign savings and issues"])

    subgraph Pipeline["ForeignBankPipeline.java - imports selected foreign-bank sources"]
        direction TB
        subgraph Citi["CitiForeignBankSource.java"]
            direction TB
            CitiMapper["CitiStatementMapper.java - maps Citi transaction tables"]
            CitiImporter["CitiStatementImporter.java - owns CitiInterestExtractor"]
            CitiResult(["CitiSourceResult.java<br/>interest facts and issues"])
            CitiMapper --> CitiImporter --> CitiResult
        end
        subgraph Hsbc["HsbcHkForeignBankSource.java"]
            direction TB
            HsbcMapper["HsbcHkStatementMapper.java - maps three HSBC table layouts"]
            HsbcTables(["HsbcHkStatementMappingResult.java - mapped HSBC transaction tables"])
            subgraph HsbcImporter["HsbcHkStatementImporter.java"]
                HsbcExtractor["HsbcHkInterestExtractor.java - selects posted interest credits"]
                HsbcInterest(["HsbcHkInterestTable.java - normalized posted interest"])
            end
            HsbcResult(["HsbcHkSourceResult.java<br/>confirmed interest, deduplicated deposit rows, and issues"])
            HsbcMapper --> HsbcTables --> HsbcExtractor --> HsbcInterest --> HsbcResult
        end
        ResultAssembler["ForeignBankResultAssembler.java - filters tax-year facts and applies FX"]
        CitiResult --> ResultAssembler
        HsbcResult --> ResultAssembler
    end

    Input --> CitiMapper
    Input --> HsbcMapper
    ResultAssembler --> Result
```

### D003 - Treat unreadable or unresolved tables as recoverable source issues

A source PDF that cannot be read, has no supported account section, or has required columns that cannot be resolved creates an HSBC source `ERROR` issue. The source continues with other PDFs and supported tables. Normal non-interest rows do not create issues.

### D004 - Keep section dispatch separate from savings-table mapping

`HsbcHkStatementMapper.mapLayout` finds the statement date and section bounds, then dispatches each recognized section. `mapSavingsSection` handles the HKD or foreign-currency transaction layout; `mapTimeDeposits` handles the distinct deposit summary layout. Citi and HSBC both use `PdfVisualRow` in the shared PDF layout package to group text boxes on a visual line and look up boxes by coordinate. Each mapper supplies its own row and column tolerances and retains its provider-specific table rules. This keeps the main loop focused on section coordination while retaining the existing PDF anchor rules.

## Inputs, outputs, side effects, and error behavior

| Item | Design |
| --- | --- |
| Inputs | Selected HSBC HK `Pdf` values and the tax year plus FX documents already held by the foreign-bank pipeline run |
| Output | Provider-neutral dated `ForeignBankInterest` facts and recoverable issues |
| Side effects | Local PDF reads only |
| Validation | Recognized HSBC sections and table headings; posted interest requires a valid date, currency, and positive deposit amount; Time Deposit deduplication requires a nonblank number, currency, and start date |
| Errors | Unreadable or unresolved source tables produce `ERROR` issues; rows without `CREDIT INTEREST` are ignored |

## Risks / Trade-offs

- HSBC changes headings or column alignment → validate headings and required fields, then report an issue rather than guessing.
- A statement contains a long transaction description → use the existing left-attached description handling and only extract exact `CREDIT INTEREST` rows.
- HSBC's Foreign Currency Savings encoding merges text from separate visible cells into one text run → validate both the trailing amount and the box's column anchors before mapping it; report a layout issue if either is unresolved.
- Selected monthly statements overlap or omit a period → retain facts but defer coverage and duplicate detection until source metadata exists.
