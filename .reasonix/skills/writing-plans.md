---
name: writing-plans
description: Use when you have a spec or requirements for a multi-step task, before touching code
---
# Writing Plans (adapted for Reasonix Code)

> **Adapted from [obra/superpowers](https://github.com/obra/superpowers)**

## Overview

Write comprehensive implementation plans with bite-sized tasks. Document everything: which files to touch, code to write, how to test.

**Announce at start:** "I'm using the writing-plans skill to create the implementation plan."

## Scope Check

If the spec covers multiple independent subsystems, suggest breaking into separate plans — one per subsystem. Each plan should produce working, testable software on its own.

## File Structure

Before defining tasks, map out which files will be created or modified and what each one is responsible for.

- Design units with clear boundaries and well-defined interfaces
- Prefer smaller, focused files over large ones that do too much
- In existing codebases, follow established patterns

## Bite-Sized Task Granularity

**Each step is one action (2-5 minutes):**
- "Write the failing test" — step
- "Run it to make sure it fails" — step
- "Implement the minimal code to make the test pass" — step
- "Run the tests and make sure they pass" — step
- "Commit" — step

## Plan Document Structure

**Every plan starts with:**
- Goal, architecture overview, tech stack

**Each task includes:**
- Files to create/modify
- Exact code for each step
- Commands with expected output
- Test code (using RED-GREEN-REFACTOR)

## No Placeholders

Every step must contain the actual content. Never write:
- "TBD", "TODO", "implement later"
- "Add appropriate error handling" (without specifics)
- "Write tests for the above" (without actual test code)
- "Similar to Task N" (repeat the code)

## Remember
- Exact file paths always
- Complete code in every step
- Exact commands with expected output
- DRY, YAGNI, TDD, frequent commits

## Self-Review

After writing the complete plan:
1. **Spec coverage:** Can you point to a task for each spec requirement?
2. **Placeholder scan:** Any TBD/TODO/incomplete sections? Fix them.
3. **Type consistency:** Do method signatures and names match across tasks?

## Execution Handoff

After saving the plan, tell the user the plan is ready and ask which execution approach they prefer. Then use the appropriate skill to execute.
