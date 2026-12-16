# Proposal

## Why

The foreign-bank pipeline currently accepts Citi statements only. The supplied HSBC Hong Kong eStatements contain dated HKD and USD savings-interest credits for 2025/26, but the system cannot yet import or report them.

## What Changes

- Add HSBC Hong Kong as a selectable `FOREIGN_BANK` source.
- Map the supported HSBC Savings and Foreign Currency Savings transaction-history table layout from positioned PDF text.
- Extract `CREDIT INTEREST` rows with their transaction date, account currency, and credited amount.
- Recognize the separate Time Deposits section and retain each deposit's identity, currency, principal, start date, maturity date, and stated maturity value for later matching to an actual payout. Repeated monthly appearances of one deposit represent one instrument, not repeated income.
- Feed the resulting provider-neutral interest facts through the existing foreign-bank result assembler and FX conversion path.
- Report unreadable, unsupported, or unresolved HSBC table layouts as source issues instead of assuming zero interest.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `foreign-savings-statement-import`: support HSBC Hong Kong savings-interest statement import alongside Citi.
- `pipeline-source-registration`: register and select HSBC Hong Kong as a foreign-bank source.

## Impact

- Adds HSBC-specific source input, mapper, extractor, importer, source result, and factory classes.
- Extends `ForeignBankSourceType` and the foreign-bank factory map.
- Reuses `PdfLayoutExtractor`, `PdfTableExtractor`, `ForeignBankInterest`, `ForeignBankResultAssembler`, and existing FX inputs. HSBC mapping handles its PDF text runs that span visible transaction columns.
- The supplied Time Deposits section contains an unmatured USD deposit. Its projected maturity value is not a posted 2025/26 interest credit. Final payout matching remains to be implemented and verified against a post-maturity statement.
- Does not change the managed-investment or self-directed-investment pipelines.
