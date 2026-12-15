# pdf-layout-table-extraction Specification

## Purpose

Convert visually structured PDF text into reviewable logical tables while leaving provider-specific document and tax interpretation outside the reusable layer.

## Requirements

### Requirement: Positioned PDF layout evidence
The system SHALL extract non-blank PDF text as ordered text boxes containing page number and visible left, top, right, and bottom bounds.

#### Scenario: PDF has positioned text
- **WHEN** a caller supplies a readable PDF containing text
- **THEN** the layout result contains each non-blank text fragment with its page and visible bounds

#### Scenario: PDF cannot be read
- **WHEN** PDF content cannot be read by the underlying parser
- **THEN** layout extraction reports the read failure to its caller without creating a partial logical table

### Requirement: Provider-defined anchor table extraction
The system SHALL map text boxes inside a provider-defined table region to named columns by comparing the declared left or right body edge with each column target position and table-specific tolerance.

#### Scenario: Anchored transaction row
- **WHEN** a text box's declared body edge is within the configured tolerance of exactly one column target
- **THEN** the extracted row contains that text in the named column

#### Scenario: Long left-attached description
- **WHEN** a left-attached description starts at its declared anchor but extends across later visual space
- **THEN** the extractor retains the text in its declared column without treating the extension as a numeric value

### Requirement: Reviewable generic layout conditions
The system SHALL return deduplicated generic issue codes when a text box cannot be matched to a declared anchor or matches more than one declared anchor.

#### Scenario: Unmatched text box
- **WHEN** a text box in the selected region has no matching anchor and cannot continue an active left-attached column
- **THEN** the result includes `UNMATCHED_TEXT_BOX`

#### Scenario: Ambiguous text box
- **WHEN** a text box falls within tolerance of more than one declared column target
- **THEN** the result includes `AMBIGUOUS_TEXT_BOX`
