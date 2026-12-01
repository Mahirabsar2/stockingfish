---
description: Plan a behavior-preserving refactor with characterization tests and reversible steps.
---
# Refactor planning procedure

This is a portable procedure, not proof of an AndroidHarness command registration.

1. Identify the problem, public behavior to preserve and exact source scope.
2. Read the relevant module map, entry points and test commands; use existing checks first.
3. Write a characterization test and prove that it detects an intentional disposable change.
4. Establish a seam, then plan one small behavior-preserving change per verified step.
5. Keep feature changes separate. Stop for approval if expected behavior or the accepted specification must change.
6. Record tests, failed attempts, rollback and updated context. Do not report an independent review when delegation failed.
