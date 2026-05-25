---
name: dispatching-parallel-agents
description: Use when facing 2+ independent tasks that can be worked on without shared state or sequential dependencies
---
# Dispatching Parallel Agents (adapted for Reasonix Code)

> **Adapted from [obra/superpowers](https://github.com/obra/superpowers)**
>
> **Note:** This skill was designed for platforms with concurrent subagent dispatch. In Reasonix Code, the principle of isolating independent investigations still applies — tackle unrelated problems one at a time but with focused context, rather than mixing them together.

## Overview

When you have multiple unrelated issues (different test files, different subsystems, different bugs), investigating them mixed together wastes time. Each investigation is independent and should be handled separately.

**Core principle:** Isolate each independent problem. Handle them one at a time with full focus.

## When to Use

**Use when:**
- 3+ test files failing with different root causes
- Multiple subsystems broken independently
- Each problem can be understood without context from others
- No shared state between investigations

**Don't use when:**
- Failures are related (fix one might fix others)
- Need to understand full system state

## The Pattern

### 1. Identify Independent Domains

Group failures by what's broken. Each domain is independent.

### 2. Create Focused Tasks

Each task gets:
- **Specific scope:** One test file or subsystem
- **Clear goal:** Make these tests pass
- **Constraints:** Don't change other code

### 3. Execute Sequentially with Focus

Handle each independent domain one at a time. Give each your full attention.

### 4. Review and Integrate

When done:
- Verify fixes don't conflict
- Run full test suite
- Integrate all changes

## When NOT to Use

- **Related failures:** Fixing one might fix others — investigate together first
- **Need full context:** Understanding requires seeing entire system
- **Exploratory debugging:** You don't know what's broken yet
- **Shared state:** Issues would interfere (editing same files, using same resources)

## Key Benefits

1. **Focus** — Each task has narrow scope, less context to track
2. **Independence** — Tasks don't interfere with each other
3. **Clarity** — Each investigation produces a clean result
