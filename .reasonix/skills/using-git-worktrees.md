---
name: using-git-worktrees
description: Use when starting feature work that needs isolation from current workspace or before executing implementation plans
---
# Using Git Worktrees (adapted for Reasonix Code)

> **Adapted from [obra/superpowers](https://github.com/obra/superpowers)**

## Overview

Ensure work happens in an isolated workspace using `git worktree` to create a separate working directory.

**Core principle:** Isolate your work to protect the current branch from changes.

**Announce at start:** "I'm using the using-git-worktrees skill to set up an isolated workspace."

## Step 0: Detect Existing Isolation

Check if you're already in a linked worktree:

```bash
GIT_DIR=$(cd "$(git rev-parse --git-dir)" 2>/dev/null && pwd -P)
GIT_COMMON=$(cd "$(git rev-parse --git-common-dir)" 2>/dev/null && pwd -P)
BRANCH=$(git branch --show-current)
```

**If `GIT_DIR != GIT_COMMON` (and not a submodule):** Already in a linked worktree. Skip creation.
**If `GIT_DIR == GIT_COMMON`:** In normal repo. Ask user if they want an isolated worktree.

## Step 1: Create Worktree (if needed)

```bash
git worktree add .worktrees/<branch-name> -b <feature-branch>
cd .worktrees/<branch-name>
```

**Safety:** Ensure `.worktrees/` is in `.gitignore` before creating worktree.

## Step 2: Project Setup

```bash
# Auto-detect and run appropriate setup:
# Java/Maven: ./mvnw clean compile -DskipTests
# Node.js: npm install
# Python: pip install -r requirements.txt
# Rust: cargo build
```

## Step 3: Verify Clean Baseline

Run tests to ensure workspace starts clean:

```bash
./mvnw test  # or npm test / pytest / cargo test
```

**If tests fail:** Report failures, ask whether to proceed.
**If tests pass:** Report ready.

## Quick Reference

| Situation | Action |
|-----------|--------|
| Already in linked worktree | Skip creation |
| User declines worktree | Work in place |
| `.worktrees/` exists | Use it |
| Directory not ignored | Add to .gitignore first |
| Permission error | Work in current directory |

## Red Flags

**Never:**
- Create a worktree when already in one
- Skip `.gitignore` verification
- Skip baseline test verification
- Proceed with failing tests without asking
