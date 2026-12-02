---
name: money-manager-pr-merge
description: Verify a Money Manager pull request before merging it into develop, including the Qodana report for the current PR commit.
---

# Review Qodana before merging

- Open the `qodana-report` artifact from the successful Android CI run for the current PR commit, even when CI is green. The job annotations show a limited set of findings. Use `qodana.sarif.json` in the artifact to review the full list.
- Verify `UnusedSymbol` findings before removing declarations. Metro-generated code and Compose `@Preview` functions can be reported as unused. Confirm how each relevant declaration is used and address confirmed unused declarations introduced by the PR before merging.
- If the matching report is missing or unreadable, recover the artifact or rerun the check before merging.
