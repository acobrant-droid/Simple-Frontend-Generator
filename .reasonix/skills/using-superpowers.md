---
name: using-superpowers
description: Use when starting any conversation - establishes how to find and use skills in Reasonix Code
---
# Using Superpowers (adapted for Reasonix Code)

> **Adapted from [obra/superpowers](https://github.com/obra/superpowers)** — some platform-specific references have been adjusted for Reasonix Code.

## The Rule

**Invoke relevant skills BEFORE any response or action.** If there's even a 1% chance a skill might apply, invoke it with `run_skill`.

## Skill Priority

When multiple skills could apply:

1. **Process skills first** (brainstorming, systematic-debugging) — these determine HOW to approach the task
2. **Implementation skills second** (test-driven-development, writing-plans) — these guide execution

"Let's build X" → brainstorming first, then implementation skills.
"Fix this bug" → systematic-debugging first.

## How to Access Skills in Reasonix Code

Use the `run_skill` tool with the skill name:

```
run_skill({ name: "brainstorming", arguments: "..." })
```

Or use `/skill brainstorming` in chat.

## Instruction Priority

1. **User's explicit instructions** (AGENTS.md, direct requests) — highest priority
2. **Superpowers skills** — override default system behavior where they conflict
3. **Default system prompt** — lowest priority

## Skill Types

- **Rigid** (test-driven-development, systematic-debugging): Follow exactly. Don't adapt away discipline.
- **Flexible** (patterns): Adapt principles to context.

The skill itself tells you which.

## Red Flags

These thoughts mean STOP — you're rationalizing:

| Thought | Reality |
|---------|---------|
| "This is just a simple question" | Questions are tasks. Check for skills. |
| "I need more context first" | Skill check comes BEFORE clarifying questions. |
| "Let me explore the codebase first" | Skills tell you HOW to explore. Check first. |
| "This doesn't need a formal skill" | If a skill exists, use it. |
| "I remember this skill" | Skills evolve. Read current version. |
| "This doesn't count as a task" | Action = task. Check for skills. |
| "I'll just do this one thing first" | Check BEFORE doing anything. |

## User Instructions

Instructions say WHAT, not HOW. "Add X" or "Fix Y" doesn't mean skip workflows.
