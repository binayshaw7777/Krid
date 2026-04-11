# Krid Agent Guide

This repository builds `Krid`, a Jetpack Compose activity-grid library inspired by GitHub, LeetCode, and habit heatmaps.

## Source Of Truth
- Global repo rules: `.agents/Rules.md`
- Current execution plan: `.agents/Plan.md`
- Progress tracking: `.agents/Checklist.md`
- Reusable agent skills: `.agents/skills/`

## Working Agreement
- Read `.agents/Rules.md` before editing code.
- Update `.agents/Checklist.md` when a task starts or finishes.
- Keep changes scoped; do not mix design-system work, algorithm work, and publishing work in one patch unless required.
- Prefer adding extension points over hard-coding UI assumptions.
- The `:krid` module is the product. The `:app` module is a sample playground and validation surface.

## Ownership Split
- `:krid`
  Library API, layout engine, rendering, semantics, theming, defaults, tests, documentation.
- `:app`
  Playground UI, preview/demo data, control panels, debugging surfaces, example integrations.
- `.agents`
  Collaboration docs, rules, plans, checklists, skills, release notes drafts.

## Expected Quality Bar
- Keep the grid visually consistent even when labels, spacing, or container size change.
- Avoid API shapes that make future animation, accessibility, or analytics hooks impossible.
- Favor immutable UI models and stable defaults.
- Verify behavior with at least one build before closing substantial work.
