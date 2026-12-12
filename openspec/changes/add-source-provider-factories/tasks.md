# Tasks

## 1. Provider-source registration foundation

- [x] 1.1 Implement generic `SourceFactoryDispatcher<S, I, R>`, `SourceFactory<I, R>`, and `SourceFlow<R>` contracts. A factory receives opaque pipeline-owned input and creates a flow whose `runImport()` returns source results. The dispatcher returns an absent flow for an unregistered source `S`; each outer pipeline owns its resulting issue. Document inputs, outputs, side effects, validation, and recoverable-error behavior in Javadoc; verify `mvn -q -DskipTests compile` succeeds. Do not add tests unless explicitly requested.
  - Evidence: Added the three generic contracts in `com.helper.pipeline.source`; `mvn -q -DskipTests compile` passed after removing the unused HSBC mapper shell that depended on the previously deleted legacy `Mapper` interface.
- [x] 1.2 Add `ManagedInvestmentSource`/`ManagedInvestmentSourceInput` and `ForeignSavingsSource`/`ForeignSavingsSourceInput` in their pipeline packages. Keep existing list-based pipeline inputs temporarily so current callers continue to compile; each provider-specific source input is added with its source flow. Do not add tests unless explicitly requested.
  - Evidence: Added the two source enums and opaque input marker interfaces; `mvn -q -DskipTests compile` passed.
- [x] 1.3 Add domain-owned recoverable issue codes for an unregistered selected source. The managed and foreign pipeline tasks verify that their assembled results retain those issues while continuing other selected source groups. Do not add tests unless explicitly requested.
  - Evidence: Added `ManagedInvestmentIssueCode.SOURCE_NOT_REGISTERED` and `ForeignSavingsIssueCode.SOURCE_NOT_REGISTERED`; `mvn -q -DskipTests compile` passed. Integration retention remains with tasks 2.2 and 3.2.

## 2. Managed-investment source registration

- [x] 2.1 Rename `JpmpiImportResult` to `JpmpiSourceResult`, then create the JPMPI managed-investment source input, flow, and factory that compose the existing JPMPI provider, mapper, and importer. Verify compilation and the existing JPMPI mapper/importer tests; task 2.2 verifies the source flow through the managed pipeline. Do not add tests unless explicitly requested.
  - Evidence: Added `JpmpiSourceInput`, `JpmpiManagedInvestmentSource`, and `JpmpiManagedInvestmentSourceFactory`; renamed the existing result and its callers; `mvn -q -DskipTests compile` and `mvn -q -Dtest=JpmpiImporterTest,JpmpiMapperTest test` passed without adding tests.
- [ ] 2.2 Change `ManagedInvestmentPipelineInput` to an immutable `Map<ManagedInvestmentSource, ManagedInvestmentSourceInput>`, then refactor `ManagedInvestmentPipeline` to use its owned dispatcher for every selected source, collect source results, and invoke `ManagedInvestmentResultAssembler` once; verify the existing local JPMPI tax-calculator flow still produces its managed-investment result. Do not add tests unless explicitly requested.
- [ ] 2.3 Wire the default JPMPI source-factory map through the managed-investment top-level pipeline factory while allowing an explicit factory map at construction; verify an unregistered managed source is reported and a registered JPMPI source still runs. Do not add tests unless explicitly requested.

## 3. Foreign-savings source registration

- [x] 3.1 Create the Citi foreign-savings source input, flow, and factory that compose the existing Citi mapper, extractor, and importer. Verify compilation and the existing Citi mapper/importer/extractor tests; task 3.2 verifies the source flow through the foreign-savings pipeline. Do not add tests unless explicitly requested.
  - Evidence: Added `CitiForeignSavingsSourceInput`, `CitiForeignSavingsSource`, and `CitiForeignSavingsSourceFactory`; `mvn -q -DskipTests compile` and `mvn -q -Dtest=CitiStatementMapperTest,CitiStatementImporterTest,CitiSavingsExtractorTest test` passed without adding tests.
- [ ] 3.2 Change `ForeignSavingsPipelineInput` to an immutable `Map<ForeignSavingsSource, ForeignSavingsSourceInput>`, then refactor `ForeignSavingsPipeline` to use its owned dispatcher for every selected source, retain unsupported-source issues, and call `ForeignSavingsResultAssembler` once; verify the existing Citi tax-calculator flow retains the same foreign-savings result. Do not add tests unless explicitly requested.
- [ ] 3.3 Wire the default Citi source-factory map through the foreign-savings top-level pipeline factory while allowing an explicit factory map at construction; verify an unregistered source does not stop a registered Citi source. Do not add tests unless explicitly requested.

## 4. Integration records

- [ ] 4.1 Update the relevant OpenSpec design/task evidence with the completed JPMPI and Citi registration behavior, keeping self-directed investment explicitly deferred; verify `openspec validate add-source-provider-factories --strict` passes.
- [ ] 4.2 Run `mvn -q -DskipTests compile` and the existing manual JPMPI and Citi tax-calculator flows; record their outputs and any deferred verification in this change's task evidence. Do not create or modify tests unless explicitly requested.
