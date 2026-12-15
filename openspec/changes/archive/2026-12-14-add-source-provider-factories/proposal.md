# Proposal: Add source-provider factories

## Why

Managed investment and foreign-bank pipelines currently hardcode their only provider inside the pipeline. Adding another provider requires changing the pipeline's constructor and run logic instead of registering one provider-specific assembly flow.

This implements the deferred provider-keyed source selection described in the archived [managed-investment onboarding design](../archive/2026-11-24-onboard-managed-investment/design.md). It also gives the completed Citi foreign-bank path the same extension point before HSBC HK is onboarded.

## What Changes

- Add a provider-source factory registration structure for managed-investment and foreign-bank pipelines.
- Let each provider factory assemble its own mapper, extractor where required, importer, and provider-specific source result flow.
- Let a calculation run select only registered sources and supply pipeline-owned opaque source inputs without changing the pipeline interface for each new provider.
- Make `TaxCalculationRequest` the public run boundary: it holds typed inputs keyed by selected top-level pipeline, while `Registry` remains internal calculator state.
- Keep each top-level pipeline's source-result type specific to its income domain.
- Refactor self-directed investment so registered broker source flows produce raw facts, which `InvestmentAssemblyPipeline` resolves and consolidates before category preparation.

## Capabilities

### New Capabilities

- `pipeline-source-registration`: Register provider-specific source flows within a supported top-level tax pipeline and select them per calculation run.

### Modified Capabilities

None.

## Impact

This refactors `ManagedInvestmentPipeline` and `ForeignBankPipeline`, their inputs, and the tax-calculator composition path. It provides the registration structure used by future JPMPI alternatives and HSBC HK foreign-bank sources. It also implements the distinct self-directed broker-source path while preserving IBKR as the initially registered broker.
