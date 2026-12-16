---
name: provider-testing
description: Use when the user explicitly requests unit tests or runnable manual flows for a Tax-Calculator source provider or pipeline stage.
---

# Provider test coverage

The user decides when tests are needed. Do not create tests or manual flow classes without an explicit request.

When requested, inspect a comparable provider's **whole** test group before writing files. Compare its mapper, extractor, importer, pipeline or source tests, shared fixtures, and runnable manual flows. Cover the corresponding stages for the new provider where they apply; explain any intentionally omitted stage.

Use controlled fixtures so unit tests do not rely on private PDFs or network access. Manual flow classes may read local statement files and should accept paths as arguments, following the comparable provider's convention. Run the relevant tests and flows, then report their observed results separately.

Follow `AGENTS.md` for test, commit, and push restrictions.
