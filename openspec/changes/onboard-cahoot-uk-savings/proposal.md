# Proposal

## Why

The calculator has a UK savings income aggregate but no registered pipeline that can read Cahoot's annual account summary. The supplied 2025/26 summary reports zero interest; the same format should also work when a future summary reports positive interest.

## What Changes

- Add a selectable UK savings pipeline with Cahoot as its first source.
- Read each account's gross interest from a Cahoot annual PDF and retain the account-level evidence.
- Check the summary's tax year against the requested year and report unreadable amounts rather than treating them as zero.
- Send each account's annual GBP interest to `UkSavingsIncome` as a savings source through `IncomeAssembler`.

## Capabilities

### New Capabilities

- `uk-savings-annual-summary-import`: import annual gross-interest figures from UK bank tax summaries.

### Modified Capabilities

None. The new UK-savings capability owns its pipeline selection and Cahoot source behavior.

## Impact

Adds a Cahoot PDF source and UK savings pipeline contracts, registration, and income assembly. The existing foreign-bank and managed-investment pipelines remain separate.
