---
name: finishing-a-development-branch
description: Use when implementation is complete, all tests pass, and you need to decide how to integrate the work
---
# Finishing a Development Branch (adapted for Reasonix Code)

> **Adapted from [obra/superpowers](https://github.com/obra/superpowers)**

## Overview

Guide completion of development work by verifying tests and presenting structured options for next steps.

**Core principle:** Verify tests → Present options → Execute choice.

**Announce at start:** "I'm using the finishing-a-development-branch skill to complete this work."

## The Process

### Step 1: Verify Tests

**Before presenting options, verify tests pass:**

```bash
# Run project's test suite
./mvnw test  # or npm test / cargo test / pytest
```

**If tests fail:** Report failures. Cannot proceed until tests pass.
**If tests pass:** Continue to Step 2.

### Step 2: Present Options

```
Implementation complete. What would you like to do?

1. Merge to [branch]
2. Keep as-is (handle later)
3. Discard this work
```

### Step 3: Execute Choice

#### Option 1: Merge
```bash
git checkout <target-branch>
git merge <feature-branch>
git branch -d <feature-branch>
```

#### Option 2: Keep As-Is
Report branch name and current state.

#### Option 3: Discard
Confirm before deleting:
```
This will permanently delete the branch <name>. Type 'discard' to confirm.
```
Then:
```bash
git branch -D <feature-branch>
```

## Common Mistakes

- **Skipping test verification** — Always verify tests before offering options
- **No confirmation for discard** — Always require typed confirmation
- **Force-pushing without explicit request** — Never do this

## Red Flags

**Never:**
- Proceed with failing tests
- Merge without verifying tests
- Delete work without confirmation
- Force-push without explicit request
