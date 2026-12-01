# Design: Citi foreign savings import

## Context

See [proposal.md](proposal.md). The repository already contains 13 Citi Interest Booster statements from April 2025 to April 2026. They are two-page PDF statements. Interest Booster credits have descriptions containing the word `Interest`. The April and October 2025 statements also evidence one HKD time deposit's terms and normal redemption. The existing `CitiPdfExtractor` and `CitiMapper` are empty legacy shells. `ForeignSaving` already aggregates dated foreign amounts by tax-year period and converts them with the run's HMRC FX documents, but no pipeline supplies it with Citi facts.

## Goals / Non-Goals

**Goals:**

- Import the supplied Citi Interest Booster and time-deposit document formats for tax year 2025/26.
- Preserve every accepted credit's transaction date, amount, currency, and product type.
- Reuse existing foreign-savings FX calculation and add the resulting source through `IncomeAssembler`.
- Make missing coverage, duplicate statements, unsupported layouts, and missing FX visible rather than treating them as a zero result.

**Non-Goals:**

- Other Citi accounts, currencies, providers, OCR-only statements, or document formats.
- Interest calculation from balances or account rates.
- A UI, document-upload flow, or persistent artifact store.
- Changing the existing foreign-savings FX selection policy.

## Decisions

### D001 - Use a generic savings pipeline with Citi as its first source

`TaxPipelineType` gains `SAVINGS`. Its registry-bound `SavingsPipeline` accepts a `SavingsPipelineInput` containing adapter-created Citi `Pdf` values and coordinates the Citi importer. `SavingsResultAssembler` receives a list of provider-neutral `SavingsSourceResult` values and returns `SavingsPipelineResult`, which `IncomeAssembler` adds to `ForeignSavingsIncome`. The initial input deliberately names the Citi documents because only Citi is supported; later providers can extend the input or be routed through a provider map once a second savings importer exists.

**Alternative considered:** make `CitiSavingsPipeline` a top-level tax pipeline. This would make the application selection provider-specific and require a different top-level pipeline for each bank.

### D002 - Map selected Transaction History tables from PDF layout evidence

The caller provides adapter-created `List<Pdf>` through the run registry. `PdfLayoutExtractor` reads a `Pdf` once and returns a `PdfLayoutDocument` containing positioned `PdfTextBox` values. It reports visual evidence only; it does not identify tables or tax facts. `CitiStatementMapper` validates the document header, statement period, account and currency, then uses its declared table definitions to create a `CitiStatementMappingResult`: one `CitiTransactionTable` for each recognised account's **Transaction History** table plus recoverable mapping issues. It deliberately ignores balances, account summaries, rates, booking details, and non-transaction tables. An unrecognized table within the Transaction History section produces an `ERROR` issue: the mapper does not create rows from it, while the importer continues with other recognised tables. `CitiSavingsExtractor` selects and normalizes only savings-interest rows from those transaction-history tables into `CitiSavingsInterestTable`. Both are separate ingestion components; `CitiStatementImporter` then packages the extracted table, source evidence, and local issues.

The generic table mapper defined in the [PDF layout table extraction change](../pdf-layout-table-extraction/design.md) uses **anchor matching**, not inferred column-width lanes. The provider supplies a `PdfTableDefinition` with a table locator and an ordered column definition for every required field: its source heading or fixed target position, its body attachment edge (`LEFT` or `RIGHT`; no centre option initially), and an empirical horizontal anchor tolerance in PDF points. The mapper groups boxes into visual rows. For every row and declared column, it compares the box's declared body edge with the column's target x position and accepts the closest candidate within that definition's tolerance. Competing matches or an unmatched required box become layout issues rather than guessed values.

For Citi, the locator starts from the recognised account heading, then finds that account's following `Transaction Activities` label. It identifies the table body from its repeating row shape, rather than from the next account heading. A primary Interest Booster transaction row has both the transaction-date anchor at about x=45 and the value-date anchor at about x=96. Its remaining boxes attach to the fixed description, reference, withdrawal, deposit, and balance anchors. A description-only continuation has no date anchors and attaches to the preceding row through the description anchor. A Closing Balance, Total, or explanatory row lacks the two-date primary-row signature and ends the imported transaction body.

The table can continue to the next PDF page. When the next page has the same account marked as continued, the mapper carries the open table forward and applies the same row-shape rules there; it does not require `Transaction Activities` to be repeated. The supplied September and October 2025 statements demonstrate this: the first-page activity rows continue onto page 2, where a Closing Balance then stops the table. Therefore, an Interest Booster-only statement maps correctly even without a later Time Deposit heading, while a later account heading is merely additional confirmation that the prior table has ended. A mapper must treat a missing `Transaction Activities` label after a recognised account heading as an unrecognised-table error, not as an empty account.

For HSBC, a column's target position comes from the matching extracted header's declared edge: for example, the left edge of `Transaction Details` and the right edge of `Deposit`. For Citi, the PDF does not expose Transaction Activities column headers as text or reliable vector rules, so its table definition supplies its known target x positions. The same generic extractor therefore works for both sources without embedding Citi or HSBC tax semantics. A long left-attached description may extend into later visual space because only its left edge must match; subsequent same-row text fragments belong to that description until the next declared column anchor. The mapper applies provider-declared continuation rules afterwards; for example, a no-date HSBC description continuation joins the preceding dated row.

`CitiTransactionTable` retains the complete Transaction History table and its source headings. `CitiSavingsInterestTable` has a defined savings schema: credit date, amount, currency code, and product type (`INTEREST_BOOSTER` or `FIXED_DEPOSIT`). An Interest Booster transaction whose description contains the whole word `Interest` produces `INTEREST_BOOSTER`. An Interest Booster's currency comes from its account heading; a time deposit's currency comes from its literal `C.C.Y` column. For an Interest Booster row, the amount comes directly from the selected transaction. For a time-deposit row, the extractor reads the literal `Interest` column. `CitiStatementImporter` packages that extracted table with all mapper issues; no separate raw-source evidence is retained in the Citi source result. `SavingsPipeline` filters its rows to the requested tax year, groups accepted amounts by currency and `TaxYearPeriod`, and builds the existing `ForeignSaving` sources with the existing run FX data.

**Alternative considered:** parse flat extracted text with Citi-specific regular expressions. That loses the individual amount columns and cannot safely handle long descriptions that extend across a visually adjacent column. A layout-backed table is now justified because the same pattern applies to both Citi and HSBC statements.

### D003 - Validate source coverage before treating the contribution as complete

The importer identifies an Interest Booster statement by its account reference and statement start/end dates. `SavingsPipeline` rejects duplicate identity and checks that the selected monthly periods cover 6 April 2025 through 5 April 2026 for the initial run. A time deposit is identified by account and deposit reference; its Transaction History row must contain the literal `Interest` value associated with the maturity or redemption. An unsupported or missing source produces an issue and prevents the result from being described as a complete Citi calculation. Transactions outside the requested tax year are retained only as source evidence and do not contribute to `ForeignSaving`.

**Alternative considered:** trust manually selected files and sum every recognized credit. A missing monthly statement or time-deposit maturity document would silently understate foreign savings.

### D004 - Every top-level pipeline owns a result assembler

Every top-level pipeline owns a dedicated result assembler, even if it currently has one provider. `SavingsSourceResult` is the shared per-provider source-result contract. `CitiStatementImporter` returns `CitiSavingsSourceResult`, which implements that contract and contains the imported table, source evidence, and local issues only. A future provider returns its own concrete result that implements the same contract. `SavingsResultAssembler` accepts `List<SavingsSourceResult>`, performs tax-year filtering, coverage validation, FX-source wiring, and creates `SavingsPipelineResult`. `SavingsPipeline` coordinates its selected importers and assembler. This leaves one stable join point when a second savings provider is added. `IncomeAssembler` remains the single bridge from a pipeline result to `ForeignSavingsIncome`; neither importer, mapper, nor result assembler mutates an income aggregate.

### D005 - Retrieve monthly credits and time-deposit interest from different Citi document paths

Interest Booster credit evidence comes from Citi banking **eStatements**: in Citi Online, choose **Services → eStatement & eAdvice → eStatement**, then select the banking account and each required statement month. In Citi Mobile, select the banking account, then **Statements**. The selected monthly PDFs must cover the requested tax year.

Time-deposit evidence comes from the time-deposit account's **Transaction History** table in the banking eStatement. Select the statement month containing its maturity or redemption. The mapper preserves the whole table, including headings; the extractor reads the literal `Interest` field from the relevant time-deposit row. Citi eAdvice may help a human inspect a deposit's terms, but it is outside this importer's input and parsing scope.

For the current HKD deposit `000002`, the October 2025 Time Deposit table supplies the literal interest value of HKD 4,743.71, but its `Value Date` is the deposit's original value date (`04/02/25`), not the redemption date. The extractor derives the credit date by matching the Time Deposit `Deposit No.` to an Interest Booster `Transfer ...RGPL<deposit number>` row. The matched transfer gives 2 October 2025 for deposit `000002`. Its amount is ignored: only its date pairs with the Time Deposit table's literal interest amount. The extractor must not use `Value Date` as the credit date.

### D006 - Report unknown Transaction History tables as errors while retaining recognised facts

The mapper treats a Transaction History table with an unknown account/table heading or an unsupported required-column shape as an `ERROR` issue. It does not create savings rows from that table. The importer retains the issue and continues importing other recognised tables and documents, so a review can show all available known facts alongside the incomplete-source error. A normal recognised non-interest transaction row is simply ignored; it is not an error.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}} }%%
flowchart TD
    Input(["SavingsPipelineInput.java<br/>selected Citi document sources"])
    Result(["SavingsPipelineResult.java<br/>foreign-saving sources and issues"])

    subgraph Savings["SavingsPipeline.java - prepares savings sources"]
        direction TB
        LayoutExtractor["PdfLayoutExtractor.java<br/>generic PDF layout component"]
        Layout(["PdfLayoutDocument<br/>positioned text boxes"])

        subgraph CitiMapper["CitiStatementMapper.java - selects a table and packages its result"]
            direction TB
            CitiDefinition(["CitiTableLayouts.java<br/>static table name, anchors, and LEFT/RIGHT alignment"])
            TableExtractor["PdfTableExtractor.java<br/>generic anchor-matching component"]
            ExtractionResult(["PdfTableExtractionResult<br/>TabularTable and layout issues"])
            MappingResult(["CitiStatementMappingResult<br/>Citi tables and mapping issues"])
        end

        Extractor["CitiSavingsExtractor.java<br/>selects and normalizes savings rows"]
        SavingsTable(["CitiSavingsInterestTable<br/>dated interest facts and source evidence"])
        CitiImporter["CitiStatementImporter.java<br/>packages Citi source facts"]
        CitiSourceResult(["CitiSavingsSourceResult.java<br/>Citi table, evidence, and issues"])
        FutureImporter["FutureSavingsImporter.java<br/>future provider import"]
        FutureSourceResult(["FutureSavingsSourceResult.java<br/>future source evidence and issues"])
        SourceResults(["List<SavingsSourceResult><br/>provider-neutral source results"])
        Assembler["SavingsResultAssembler.java<br/>validates and builds savings result"]

        LayoutExtractor --> Layout --> TableExtractor
        CitiDefinition --> TableExtractor
        TableExtractor --> ExtractionResult --> MappingResult
        MappingResult --> Extractor --> SavingsTable --> CitiImporter --> CitiSourceResult
        CitiSourceResult --> SourceResults --> Assembler
        FutureImporter --> FutureSourceResult --> SourceResults
    end

    Input --> LayoutExtractor
    Assembler --> Result

    classDef worker fill:#334155,stroke:#94a3b8,color:#ffffff
    classDef data fill:#475569,stroke:#cbd5e1,color:#ffffff
    class LayoutExtractor,TableExtractor,Extractor,CitiImporter,FutureImporter,Assembler worker
    class Input,Layout,CitiDefinition,ExtractionResult,MappingResult,SavingsTable,CitiSourceResult,FutureSourceResult,SourceResults,Result data
    style Savings fill:#111827,stroke:#6b7280,color:#ffffff
    style CitiMapper fill:#1f2937,stroke:#94a3b8,color:#ffffff
```


## Inputs, outputs, side effects, and error behavior

| Item | Design |
| --- | --- |
| Inputs | Requested tax year, selected Citi Interest Booster and time-deposit document sources, and existing monthly/yearly HMRC FX documents in the run registry |
| Output | A savings pipeline result containing a `ForeignSaving` source, source evidence, and non-fatal issues |
| Side effects | PDF reads only; no Citi network request, account mutation, or persistent storage |
| Validation | Require the Citi header, supported account type and currency, Transaction History table with preserved headings where the PDF exposes them, complete provider-defined anchor positions and tolerances, unambiguous layout-backed columns and recognized interest-row shape, unique source identity, full monthly Interest Booster coverage, and a literal time-deposit `Interest` value |
| Errors | Unreadable PDF, invalid required fields, or an unrecognized Transaction History table produce an `ERROR` issue. Missing coverage, duplicate sources, missing time-deposit `Interest` values, and missing conversion prerequisites must remain visible and cannot become a successful zero result. |

## Risks / Trade-offs

- Statement or eAdvice layout may change -> validate the header and row shape before mapping amounts; create a separate mapping change for a new layout.
- PDF text ordering can vary -> use positioned boxes and provider-declared left/right body anchors. Derive targets from extracted headings when available; otherwise use a provider's fixed positions. The tolerance is an empirical part of each table definition. Report ambiguous boxes rather than guessing.
- Citi statement periods cross tax-year boundaries -> filter by transaction credit date, not statement filename or period label.
- Existing `ForeignSaving` stores period totals rather than individual evidence -> carry `CitiInterestRecord` evidence in the savings pipeline result/artifacts until a broader source-artifact model is designed.

## Migration Plan

1. Replace the empty Citi shells with the agreed importer and mapper boundary.
2. Add `SAVINGS` registration and its registry input without changing the existing investment pipeline contracts.
3. Run the supplied 2025/26 Citi Interest Booster and time-deposit PDF set through a manual flow and inspect interest rows, coverage, FX conversion, issues, and final foreign-savings amount.
4. Keep the pipeline unselected by default until the caller supplies the Citi PDFs.
