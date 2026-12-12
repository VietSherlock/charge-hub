---
name: commit-message
description: Write, suggest or check a git commit message for charge-hub using Conventional Commits 1.0.0 with the commitlint config-conventional types and rules. Use whenever a commit is about to be made or a commit message is proposed or reviewed.
---

# Commit messages

## Format (Conventional Commits 1.0.0)

```
<type>[(scope)][!]: <description>

[body]

[footer(s)]
```

## Types (only these)

| Type | Use for |
|------|---------|
| `feat` | a new feature (MINOR in SemVer) |
| `fix` | a bug fix (PATCH in SemVer) |
| `build` | build system, Maven, dependencies |
| `ci` | CI configuration and scripts |
| `docs` | documentation only |
| `perf` | a change that improves performance |
| `refactor` | a code change that neither fixes a bug nor adds a feature |
| `revert` | reverts an earlier commit |
| `style` | formatting only, no change in meaning |
| `test` | adding or fixing tests |
| `chore` | other changes that don't touch src or tests |

## Rules

- Header: type, optional scope, optional `!`, then `: ` and the description.
- Scope is optional: a noun in parentheses naming a section of the codebase, e.g. `feat(pricing):`.
- Type is lower case. The description does not start in sentence-, start-, pascal- or upper-case
  (write `add receipt endpoint`, not `Add receipt endpoint`) and does not end with `.`.
- Header at most 100 characters. Body and footer lines at most 100 characters (URLs exempt).
- Body and footers each start after one blank line. The body is free-form.
- Footers use git-trailer format: `Token: value` or `Token #value`; tokens use `-` instead of
  spaces (`Refs: #12`, `Reviewed-by: ...`).
- Breaking change: `!` before the `:` and/or a footer `BREAKING CHANGE: <what breaks>`.
  `BREAKING CHANGE` is always upper case; `BREAKING-CHANGE` means the same.
- No `Co-Authored-By` line or any other AI attribution.
- Show the diff and the proposed message, and commit only after approval (see CLAUDE.md).

## Examples

```
docs: add CLAUDE.md and AI-LOG.md
```

```
build: enable virtual threads and add Modulith verify test
```

```
feat(pricing)!: return money as amount and currency objects

Cost estimates now return {"amount":"12.34","currency":"EUR"} instead of a bare number.

BREAKING CHANGE: clients must read estimate.total.amount instead of estimate.total.
```

Sources: https://www.conventionalcommits.org/en/v1.0.0/ and
https://github.com/conventional-changelog/commitlint/tree/master/%40commitlint/config-conventional
