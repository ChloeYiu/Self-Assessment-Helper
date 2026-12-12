# Spec Delta

## Purpose

Allow each selected tax pipeline to import document groups through registered provider-specific source flows without changing that pipeline for every new provider.

## ADDED Requirements

### Requirement: R1 Pipeline-owned source selection
The system SHALL accept selected opaque source inputs keyed by a source identity owned by the managed-investment or foreign-savings pipeline.

#### Scenario: Multiple selected sources
- **WHEN** a calculation input contains source inputs for two registered sources in the same top-level pipeline
- **THEN** the pipeline creates and runs each matching provider source flow and assembles one pipeline result

### Requirement: R2 Pipeline-owned provider registration
The system SHALL let each top-level document pipeline own a typed source-factory dispatcher containing the provider source flows it supports.

#### Scenario: Registered provider is not selected
- **WHEN** a provider source flow is registered but its document group is absent from a calculation input
- **THEN** the pipeline does not invoke that source flow

### Requirement: R3 Provider-specific source isolation
The system SHALL keep source acquisition, mapping, extraction where needed, and importing inside the selected provider source flow before it returns that pipeline's shared source-result contract.

#### Scenario: Citi foreign-savings document
- **WHEN** a caller selects a Citi document group for foreign savings
- **THEN** the Citi source flow creates Citi facts and recoverable issues before the foreign-savings assembler receives its provider-neutral source result

### Requirement: R4 Unsupported selected provider
The system SHALL make an unregistered provider selected for a pipeline visible as a recoverable calculation issue and SHALL continue processing other selected registered providers.

#### Scenario: One unsupported and one supported source
- **WHEN** a foreign-savings input selects Citi and an unregistered source
- **THEN** the system imports Citi and returns an issue identifying the unregistered source

### Requirement: R5 Self-directed investment remains unchanged
The system SHALL preserve the existing self-directed investment assembly path until a separate change defines how multiple raw broker imports enter security support resolution and source consolidation.

#### Scenario: Self-directed selection
- **WHEN** a calculation selects self-directed investment
- **THEN** it continues to use its existing IBKR assembly configuration and consolidation behavior
