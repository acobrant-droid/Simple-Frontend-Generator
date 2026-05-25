---
name: subagent-driven-development
description: Use when executing implementation plans with independent tasks — each task dispatched as a focused unit of work
---
# Subagent-Driven Development (adapted for Reasonix Code)

> **Adapted from [obra/superpowers](https://github.com/obra/superpowers)** 
> 
> **Note:** This skill is designed for platforms with subagent-dispatch tools (Task tool in Claude Code). In Reasonix Code, you can adapt the approach by executing tasks sequentially in the current session with focused context per task. See `executing-plans` as an alternative.

## Overview

Execute a plan by working through each task with focused, isolated attention. After each task, do a spec compliance review then a code quality review.

**Core principle:** Focus per task + two-stage review (spec then quality) = high quality, fast iteration

**Continuous execution:** Do not pause to check in with your human partner between tasks. Execute all tasks without stopping. The only reasons to stop are: a blocker you cannot resolve, ambiguity that genuinely prevents progress, or all tasks complete.

## When to Use

Use `subagent-driven-development` when:
- Tasks are mostly independent
- You're staying in the same session
- Each task benefits from focused attention

Use `executing-plans` when:
- Tasks are tightly coupled
- You need human checkpoints between tasks

## The Process

1. **Read the plan** once, extract all tasks with full text
2. **Create a todo_write** with all tasks
3. **For each task:**
   - Mark as in_progress
   - Gather the full task text + context
   - Implement following TDD (test-driven-development)
   - Self-review for spec compliance: does the code match the spec?
   - Code quality review: is the implementation well-built?
   - Fix any issues found
   - Mark task complete
4. **After all tasks:** Verify full test suite passes, then present options to the user

## Handling Issues

**If you need more context:** Gather it before implementing — don't guess.

**If a task is blocked:**
1. If it's a context problem, gather more context
2. If the task is too large, break it into smaller pieces
3. If the plan itself is wrong, escalate to the human

## Red Flags

**Never:**
- Start implementation on main/master without explicit user consent
- Skip reviews (spec compliance OR code quality)
- Proceed with unfixed issues
- Move to next task while either review has open issues

## Advantages

- Fresh focus per task (no confusion)
- Each task gets complete attention
- Review checkpoints catch issues early
- Catches issues early (cheaper than debugging later)
