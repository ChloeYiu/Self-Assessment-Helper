# Design

## Context

`UK_SAVINGS` and `UkSavingsIncome` exist, but the default pipeline catalog has no UK savings definition. `SavingIncome.addReportedAmount` accepts a provider-reported GBP total. Cahoot's supplied 2025/26 annual summary has two account rows, each with explicit £0.00 gross interest and `NIL` tax deducted. It provides a tax-year period but no individual interest payment dates. Its balance and rate columns are distinct from interest paid.

## Goals / Non-Goals

**Goals:** Parse the same Cahoot layout with zero or positive gross interest; preserve account-level evidence; add one selected UK savings contribution to the calculator.

**Non-Goals:** Invent payment dates, calculate interest from balances/rates, or import Cahoot monthly transactions.

## Decisions

### D001 — Use annual reported amounts

The Cahoot reader extracts each account's gross-interest cell, the summary's tax-year dates, and a stable account reference. The UK savings result assembler sums the GBP amounts once per selected summary and keeps the account-level records available for reporting. The account rows form a list in `CahootSourceResult`; no separate tabular-table model is needed for this annual summary. It does not create `LocalSaving` monthly entries because the PDF does not state payment dates.

### D002 — Keep source selection in the UK savings pipeline

The top-level `UkSavingsPipeline` uses a Cahoot source factory and a `UkSavingsResultAssembler`, matching the existing provider-source pattern. `TaxPipelineCatalog` registers `UK_SAVINGS`; `IncomeAssembler` routes its result to `UkSavingsIncome.addReportedAmount`. A caller selects the Cahoot PDF through the calculation request. The local `TaxCalculatorFlow` owns the sample paths and constructs that request; it selects the supplied Cahoot PDF only for 2025/26. Other callers provide a summary for the requested year.

The UK savings pipeline uses the reported GBP interest directly. `TaxCalculator` still initializes its shared FX documents for every calculation run; changing that resource policy is outside this Cahoot source integration.

```mermaid
%%{init: {"flowchart": {"curve": "linear"}} }%%
flowchart TD
    Input(["UkSavingsPipelineInput.java (proposed) — selected Cahoot PDF"])
    subgraph Pipeline["UkSavingsPipeline.java (proposed) — coordinates UK savings sources"]
        direction TB
        Factory["CahootUkSavingsSourceFactory.java — creates selected source"]
        subgraph Source["CahootUkSavingsSource.java — runs one source"]
            direction TB
            subgraph Importer["CahootSummaryImporter.java — imports one summary"]
                direction TB
                PdfText["PdfTextExtractor.java — extracts ordered PDF text"]
                Text(["PdfTextDocument.java — ordered text lines"])
                Mapper["CahootSummaryMapper.java — reads annual account rows"]
                PdfText --> Text --> Mapper
            end
        end
        Facts(["CahootSourceResult.java — tax year, account interest, issues"])
        Assembler["UkSavingsResultAssembler.java (proposed) — validates and sums"]
        Factory --> PdfText
        Mapper --> Facts --> Assembler
    end
    Result(["UkSavingsPipelineResult.java (proposed) — GBP total, account evidence, issues"])
    Income["IncomeAssembler.java — adds reported amount to UK savings"]
    Input --> Factory
    Assembler --> Result --> Income
```

### D003 — Distinguish explicit zero from missing data

Parse the printed `Gross interest (before tax)` cell, including `£0.00`. Missing, unreadable, or ambiguous cells produce an error and cannot silently contribute zero. Validate the heading and summary tax-year dates. Do not use the closing balance, interest rate, or `Income tax taken off` as gross interest.

### D004 — Read the account-summary rows, not the explanatory page

The supplied PDF has two pages. Page 1 contains the annual summary heading and one row per account; page 2 explains the columns and repeats their names without account amounts. The existing `PdfTextExtractor` emits each page-1 amount line first, followed by the account name and separate sort-code/account-number lines. The mapper pairs that amount line with the following account reference, stopping before the next amount line. It reads the first pound amount before the tax-deducted and balance columns as gross interest. It must not count page-2 explanatory text as another account row. If the extracted text cannot distinguish adjacent rows or columns, report an issue rather than guessing from the balance or rate. A later Cahoot format may need a layout-backed mapper while keeping the same source-result contract.

## Inputs, outputs, side effects, and errors

| Item | Design |
| --- | --- |
| Input | Selected Cahoot PDF bytes and requested tax year |
| Output | Account-level GBP gross-interest evidence, summed UK savings amount, issues |
| Side effects | Read the supplied PDF; no bank API or persistent write |
| Validation | Recognized Cahoot annual-summary layout, complete account rows, matching tax year, parseable GBP amounts |
| Errors | A missing or invalid tax-year heading rejects the PDF. A mismatched requested year or unreadable account row produces an `ERROR` issue and blocks that summary's contribution. |

## Open question

- Should a second copy of the same annual summary be rejected by document identity or by matching tax year and account reference? Decide before supporting multiple Cahoot PDFs for one tax year.
