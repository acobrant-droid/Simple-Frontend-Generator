---
name: writing-skills
description: Use when creating new skills or editing existing skills in Reasonix Code — covers structure, naming, and best practices
---
# Writing Skills (adapted for Reasonix Code)

> **Adapted from [obra/superpowers](https://github.com/obra/superpowers)**

## Overview

A **skill** is a reusable instruction guide that helps future agent instances find and apply effective approaches.

**Skills are:** Reusable techniques, patterns, tools, reference guides
**Skills are NOT:** Narratives about how you solved a problem once

## Skill Types

### Technique
Concrete method with steps to follow (systematic-debugging, test-driven-development)

### Pattern
Way of thinking about problems

### Reference
Documentation, guides

## Directory Structure

Skills are stored in `.reasonix/skills/<name>.md` for project-scoped skills, or installed via `install_skill`.

Each skill is a single markdown file.

## SKILL.md Structure

**Key sections:**
- **Overview:** What is this? Core principle in 1-2 sentences.
- **When to Use:** Specific triggering conditions and symptoms
- **Core Pattern:** The main methodology or workflow
- **Quick Reference:** Table or bullets for scanning
- **Common Mistakes:** What goes wrong + fixes

## Naming Conventions

**Use active voice, verb-first:**
- ✅ `brainstorming` not `design-brainstorming`
- ✅ `writing-plans` not `plan-creation`
- ✅ `systematic-debugging` not `debugging-techniques`

**Gerunds (-ing) work well for processes:**
- `brainstorming`, `writing-plans`, `writing-skills`

## Description Field

The description should describe WHEN to use the skill, not what it does:

```
✅ "Use when implementing any feature or bugfix, before writing implementation code"
❌ "Write test first, watch it fail, write minimal code, refactor"
```

## Cross-Referencing Other Skills

When referencing other skills, use the skill name:
- ✅ `Use the writing-plans skill to create the implementation plan`
- ✅ `Follow test-driven-development for each task`

## Key Principles

- **One excellent example beats many mediocre ones**
- **Keep it concise** — every token counts
- **Use tables for reference material** — easier to scan
- **Use flowcharts only for non-obvious decision points**
- **Don't repeat what's in cross-referenced skills**

## Checklist

When creating a new skill:
- [ ] Name uses active voice, verb-first
- [ ] Description explains WHEN to use, not what it does
- [ ] Clear overview with core principle
- [ ] Concrete triggering conditions
- [ ] Step-by-step methodology
- [ ] Common mistakes or anti-patterns
- [ ] Keep it concise
