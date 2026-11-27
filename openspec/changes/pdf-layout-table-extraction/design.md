# Design: PDF layout table extraction

## Context

See [proposal.md](proposal.md). Existing `PdfTextExtractor` remains a line-oriented reader for ERI and JPMPI. Citi and future statement importers need physical text positions to preserve table columns. The generic layout layer must not know Citi, HSBC, account types, or tax treatment.

## Goals / Non-Goals

**Goals:**

- Read one `Pdf` into positioned text evidence.
- Convert a selected visual table region into a generic `TabularTable` from provider-declared anchor rules.
- Return codes for non-fatal matching conditions without constructing application-level `Issue` values.
- Keep the API small: `PdfTableExtractor.extract(layoutDocument, tableDefinition)`.

**Non-Goals:**

- OCR, image recognition, drawn-line inspection, or automatic table discovery.
- Automatic selection of provider columns, account sections, or tax facts.
- Continuation-row interpretation beyond preserving the raw row fragments for a provider mapper.
- Replacing `PdfTextExtractor` or migrating its existing ERI/JPMPI consumers.

## Component interaction

```mermaid
%%{init: {"flowchart": {"curve": "linear"}} }%%
flowchart TD
    Pdf(["Pdf<br/>raw PDF bytes and filename"])
    LayoutExtractor["PdfLayoutExtractor.java<br/>reads positioned text"]
    Layout(["PdfLayoutDocument<br/>List&lt;PdfTextBox&gt;"])
    Definition(["PdfTableDefinition<br/>region, ordered column anchors,<br/>anchor tolerance and row tolerance"])
    TableExtractor["PdfTableExtractor.java<br/>groups rows and matches anchors"]
    Result(["PdfTableExtractionResult<br/>TabularTable and issue codes"])
    ProviderMapper["Provider mapper<br/>selects definition and interprets rows"]

    Pdf --> LayoutExtractor --> Layout --> TableExtractor --> Result --> ProviderMapper
    Definition --> TableExtractor

    classDef worker fill:#334155,stroke:#94a3b8,color:#ffffff
    classDef data fill:#475569,stroke:#cbd5e1,color:#ffffff
    class LayoutExtractor,TableExtractor,ProviderMapper worker
    class Pdf,Layout,Definition,Result data
```

`PdfTextBox` is the core layout evidence: page, text, and four bounds. `PdfTableDefinition` owns the small configuration values nested `PdfTableDefinition.Region`, ordered `PdfTableColumnDefinition` entries, and the two tolerances. They are value fields, not separate pipeline stages. `PdfBodyAnchor` is an enum that chooses the relevant body-box edge: `LEFT` for descriptions and dates, `RIGHT` for amounts.

## Decisions

### D001 - Use positioned text boxes only

`PdfLayoutExtractor` returns `PdfLayoutDocument` with `PdfTextBox` values. It does not inspect vector drawing paths because the supported Citi and HSBC layouts do not require visible table lines.

**Alternative considered:** inspect drawing commands with `PDFGraphicsStreamEngine`. This adds a graphics adapter and line model without helping the current supported statements.

### D002 - Match anchor edges instead of inferring column widths

Each `PdfTableColumnDefinition` contains a fixed target x coordinate and `PdfBodyAnchor`. The table extractor compares the relevant body edge to that target using the definition's empirical `anchorTolerance`. This lets a left-attached description run long without being reclassified as an amount.

**Alternative considered:** create column ranges from header gaps. Headers can be aligned differently from their body values, and long descriptions can exceed their visual column.

### D003 - Keep provider interpretation outside the generic layer

A provider mapper identifies the account section and table region, builds/selects its definition, calls the table extractor, translates generic issue codes into project `Issue` values, and applies continuation or tax rules. The generic layer returns only `TabularTable` and `Set<PdfTableIssueCode>`.

**Alternative considered:** let the generic extractor build `Issue` objects or interpret continuations. It lacks provider source, severity, and document semantics.

## Inputs, outputs, side effects, and error behavior

| Item | Design |
| --- | --- |
| Inputs | `Pdf` for layout extraction; `PdfLayoutDocument` and `PdfTableDefinition` for table extraction |
| Output | Positioned boxes, then a `TabularTable` and deduplicated generic issue codes |
| Side effects | Local PDF read only; no network call, source mutation, or persistent storage |
| Validation | Non-blank source name/text; ordered box and region bounds; non-empty columns; non-negative tolerances |
| Fatal errors | Unreadable PDF propagates as an `IOException` to the provider mapper |
| Non-fatal conditions | Unmatched or ambiguous text boxes produce generic issue codes for the provider mapper to translate |

## Risks / Trade-offs

- A provider changes x positions → keep targets and tolerances in the provider definition; the result returns issue codes instead of silently shifting values.
- Text fragments within one description can wrap → retain raw fragments in separate rows; provider continuation logic decides whether to join them.
- A source needs OCR or non-anchor layout parsing → add a separate parser rather than broadening this component prematurely.

## Migration Plan

1. Keep the existing line-only PDF text package unchanged.
2. Complete the layout package and verify it with the supplied Citi table as a manual flow.
3. Make the Citi mapper the first consumer through its provider-defined anchors.
4. Add an HSBC definition only when the savings onboarding work reaches HSBC.
