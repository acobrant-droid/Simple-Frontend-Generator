---
name: requesting-code-review
description: Use when completing tasks, implementing major features, or before merging to verify work meets requirements
---
# Requesting Code Review (adapted for Reasonix Code)

> **Adapted from [obra/superpowers](https://github.com/obra/superpowers)**

## Overview

Review your work to catch issues before they cascade.

**Core principle:** Review early, review often.

## When to Request Review

**Mandatory:**
- After completing each significant task
- After completing major feature
- Before merge to main

**Optional but valuable:**
- When stuck (fresh perspective)
- Before refactoring (baseline check)
- After fixing complex bug

## How to Self-Review

### 1. Prepare Context
- What did you build? (Brief summary)
- What were the requirements? (From plan/spec)
- What changed? (Git diff)

### 2. Review Checklist

**Spec Compliance:**
- Does the implementation match the spec/plan?
- Are all requirements met?
- Nothing extra added that wasn't requested?

**Code Quality:**
- Is the code clean and well-structured?
- Are there tests for all new functionality?
- Do tests actually test the right thing?
- Are there any obvious bugs or edge cases missed?
- Is error handling appropriate?

### 3. Act on Findings

- Fix Critical issues immediately
- Fix Important issues before proceeding
- Note Minor issues for later

## Red Flags

**Never:**
- Skip review because "it's simple"
- Ignore Critical or Important issues
- Proceed with unfixed Important issues

## Integration

- **Subagent-Driven Development:** Review after EACH task
- **Executing Plans:** Review at natural checkpoints
- **Ad-Hoc Development:** Review before merge
